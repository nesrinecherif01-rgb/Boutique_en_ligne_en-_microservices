package org.microservices.dashboardservice.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.microservices.dashboardservice.client.CustomerApi;
import org.microservices.dashboardservice.client.CustomerDto;
import org.microservices.dashboardservice.client.OrderApi;
import org.microservices.dashboardservice.client.OrderDto;
import org.microservices.dashboardservice.client.ProductApi;
import org.microservices.dashboardservice.client.ProductDto;
import org.microservices.dashboardservice.model.DashboardStats;
import org.microservices.dashboardservice.model.DashboardStats.Kpis;
import org.microservices.dashboardservice.model.DashboardStats.Point;
import org.microservices.dashboardservice.model.DashboardStats.Ranked;
import org.microservices.dashboardservice.model.DashboardStats.ReasonCount;
import org.microservices.dashboardservice.model.DashboardStats.RecentOrder;
import org.microservices.dashboardservice.model.DashboardStats.Sources;
import org.microservices.dashboardservice.model.DashboardStats.StockAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

  private static final Logger log = LoggerFactory.getLogger(DashboardService.class);
  private static final int LOW_STOCK = 5;

  private final OrderApi orderApi;
  private final CustomerApi customerApi;
  private final ProductApi productApi;

  public DashboardService(OrderApi orderApi, CustomerApi customerApi, ProductApi productApi) {
    this.orderApi = orderApi;
    this.customerApi = customerApi;
    this.productApi = productApi;
  }

  public DashboardStats compute() {
    // Chaque source est lue separement : si un service est en panne, les autres chiffres restent affiches.
    List<OrderDto> orders = load("order-service", orderApi::all);
    List<CustomerDto> customers = load("customer-service", customerApi::all);
    List<ProductDto> products = load("product-service", productApi::all);
    Sources sources = new Sources(orders != null, customers != null, products != null);

    List<OrderDto> os = orders == null ? List.of() : orders;
    List<CustomerDto> cs = customers == null ? List.of() : customers;
    List<ProductDto> ps = products == null ? List.of() : products;

    Map<Long, String> customerNames = new HashMap<>();
    for (CustomerDto c : cs) {
      customerNames.put(c.id(), c.name());
    }
    Map<Long, String> productNames = new HashMap<>();
    for (ProductDto p : ps) {
      productNames.put(p.id(), p.name());
    }

    List<OrderDto> confirmed = os.stream().filter(o -> "CONFIRMED".equals(o.status())).toList();
    int cancelled = (int) os.stream().filter(o -> "CANCELLED".equals(o.status())).count();
    int pending = (int) os.stream().filter(o -> "PENDING".equals(o.status())).count();
    double revenue = confirmed.stream().mapToDouble(OrderDto::total).sum();

    int unitsSold = 0;
    Map<Long, double[]> byProduct = new HashMap<>();   // [chiffre d'affaires, unites]
    Map<Long, double[]> byCustomer = new HashMap<>();  // [chiffre d'affaires, commandes]
    TreeMap<String, double[]> byDay = new TreeMap<>(); // [chiffre d'affaires, commandes]

    for (OrderDto o : confirmed) {
      double[] c = byCustomer.computeIfAbsent(o.customerId(), k -> new double[2]);
      c[0] += o.total();
      c[1] += 1;
      String day = o.createdAt() != null && o.createdAt().length() >= 10
          ? o.createdAt().substring(0, 10) : "inconnue";
      double[] d = byDay.computeIfAbsent(day, k -> new double[2]);
      d[0] += o.total();
      d[1] += 1;
      if (o.items() != null) {
        for (OrderDto.ItemDto it : o.items()) {
          double[] p = byProduct.computeIfAbsent(it.productId(), k -> new double[2]);
          p[0] += it.quantity() * it.unitPrice();
          p[1] += it.quantity();
          unitsSold += it.quantity();
        }
      }
    }

    List<StockAlert> alerts = ps.stream()
        .filter(p -> p.stockQuantity() <= LOW_STOCK)
        .sorted(Comparator.comparingInt(ProductDto::stockQuantity))
        .map(p -> new StockAlert(p.id(), p.name(), p.stockQuantity()))
        .toList();
    int outOfStock = (int) ps.stream().filter(p -> p.stockQuantity() <= 0).count();

    List<RecentOrder> recent = os.stream()
        .sorted((a, b) -> Long.compare(b.id(), a.id()))
        .limit(8)
        .map(o -> new RecentOrder(o.id(),
            customerNames.getOrDefault(o.customerId(), "Client #" + o.customerId()),
            round(o.total()), o.status(), o.createdAt()))
        .toList();

    List<ReasonCount> reasons = os.stream()
        .filter(o -> "CANCELLED".equals(o.status()))
        .collect(Collectors.groupingBy(
            o -> o.failureReason() == null ? "non précisée" : o.failureReason(),
            Collectors.counting()))
        .entrySet().stream()
        .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
        .map(e -> new ReasonCount(e.getKey(), e.getValue().intValue()))
        .toList();

    List<Point> series = byDay.entrySet().stream()
        .map(e -> new Point(e.getKey(), round(e.getValue()[0]), (int) e.getValue()[1]))
        .toList();

    Kpis kpis = new Kpis(
        round(revenue), os.size(), confirmed.size(), cancelled, pending,
        os.isEmpty() ? 0 : round(100.0 * confirmed.size() / os.size()),
        confirmed.isEmpty() ? 0 : round(revenue / confirmed.size()),
        unitsSold, cs.size(), ps.size(), outOfStock, alerts.size() - outOfStock);

    return new DashboardStats(LocalDateTime.now().toString(), sources, kpis, series,
        rank(byProduct, productNames, "Produit #"), rank(byCustomer, customerNames, "Client #"),
        alerts, recent, reasons);
  }

  private <T> List<T> load(String service, Supplier<List<T>> call) {
    try {
      List<T> result = call.get();
      return result == null ? List.of() : result;
    } catch (Exception e) {
      log.warn("{} indisponible : {}", service, e.getMessage());
      return null;
    }
  }

  private List<Ranked> rank(Map<Long, double[]> data, Map<Long, String> names, String prefix) {
    return data.entrySet().stream()
        .sorted((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]))
        .limit(5)
        .map(e -> new Ranked(names.getOrDefault(e.getKey(), prefix + e.getKey()),
            round(e.getValue()[0]), (int) e.getValue()[1]))
        .toList();
  }

  private double round(double value) {
    return Math.round(value * 100.0) / 100.0;
  }
}
