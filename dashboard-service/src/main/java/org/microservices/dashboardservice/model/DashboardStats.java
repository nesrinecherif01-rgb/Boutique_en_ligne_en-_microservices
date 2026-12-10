package org.microservices.dashboardservice.model;

import java.util.List;

public record DashboardStats(
    String generatedAt,
    Sources sources,
    Kpis kpis,
    List<Point> revenueByDay,
    List<Ranked> topProducts,
    List<Ranked> topCustomers,
    List<StockAlert> stockAlerts,
    List<RecentOrder> recentOrders,
    List<ReasonCount> failureReasons) {

  /** Indique quels services ont repondu : le tableau de bord reste utilisable si l'un est en panne. */
  public record Sources(boolean orders, boolean customers, boolean products) { }

  public record Kpis(double revenue, int orders, int confirmed, int cancelled, int pending,
                     double confirmationRate, double averageBasket, int unitsSold,
                     int customers, int products, int outOfStock, int lowStock) { }

  public record Point(String date, double revenue, int orders) { }

  public record Ranked(String label, double revenue, int count) { }

  public record StockAlert(Long id, String name, int stock) { }

  public record RecentOrder(Long id, String customer, double total, String status, String createdAt) { }

  public record ReasonCount(String reason, int count) { }
}
