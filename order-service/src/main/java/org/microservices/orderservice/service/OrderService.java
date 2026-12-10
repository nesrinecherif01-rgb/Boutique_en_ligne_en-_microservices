package org.microservices.orderservice.service;

import feign.FeignException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.microservices.orderservice.client.Customer;
import org.microservices.orderservice.client.CustomerRestClient;
import org.microservices.orderservice.client.Product;
import org.microservices.orderservice.client.ProductRestClient;
import org.microservices.orderservice.dto.ItemRequest;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.exception.CustomerNotFoundException;
import org.microservices.orderservice.exception.InsufficientStockException;
import org.microservices.orderservice.exception.OrderFailedException;
import org.microservices.orderservice.exception.OrderNotFoundException;
import org.microservices.orderservice.exception.ProductNotFoundException;
import org.microservices.orderservice.exception.ServiceUnavailableException;
import org.microservices.orderservice.model.Order;
import org.microservices.orderservice.model.OrderItem;
import org.microservices.orderservice.model.OrderStatus;
import org.microservices.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
  // Création d'un logger pour enregistrer les événements et erreurs
  private static final Logger log =
          LoggerFactory.getLogger(OrderService.class);

  // Repository qui permet d'enregistrer et de consulter les commandes
  private final OrderRepository repository;

  // Client Feign qui communique avec Customer Service
  private final CustomerRestClient customerClient;

  // Client Feign qui communique avec Product Service
  private final ProductRestClient productClient;

  // Indique si la vérification préalable du stock est activée
  private final boolean stockPrecheck;

  // Constructeur avec injection des dépendances
  public OrderService(
          OrderRepository repository,
          CustomerRestClient customerClient,
          ProductRestClient productClient,

          // Lit la propriété app.stock-precheck
          // Si elle n'existe pas, la valeur true est utilisée
          @Value("${app.stock-precheck:true}") boolean stockPrecheck) {
    this.repository = repository;
    this.customerClient = customerClient;
    this.productClient = productClient;
    this.stockPrecheck = stockPrecheck;
  }

  // Récupère toutes les commandes enregistrées
  public List<Order> findAll() {

    return repository.findAll(); // appelle le repository
  }

  // Si la commande existe, elle est retournée
  // Sinon, une OrderNotFoundException est déclenchée
  public Order findById(Long id) {

    return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
  }

  // Récupère toutes les commandes d'un client donné
  public List<Order> findByCustomer(Long customerId) {
// Appelle la méthode personnalisée du repository
    return repository.findByCustomerId(customerId);
  }

  // Pas de @Transactional : un rollback local ne peut pas annuler
  // un appel HTTP déjà effectué vers product-service (compensation explicite).
  public Order createOrder(OrderRequest request) {

    // 1. Validation et fusion des lignes d'un même produit
    validate(request);
    Map<Long, Integer> quantities = new LinkedHashMap<>();
    for (ItemRequest item : request.items()) {

      // Ajoute la quantité à celle déjà demandée pour le même produit
      // Integer::sum additionne les quantités
      quantities.merge(
              item.productId(),
              item.quantity(),
              Integer::sum);
    }

    // 2. Le client existe-t-il ?
    checkCustomer(request.customerId());

    // 3. Les produits existent-ils, le stock est-il suffisant ?
    List<OrderItem> items = new ArrayList<>();
    double total = 0;
    for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
      Product product = fetchProduct(entry.getKey());
      if (stockPrecheck && product.stockQuantity() < entry.getValue()) {
        throw new InsufficientStockException(product.id());
      }
      items.add(new OrderItem(product.id(), entry.getValue(), product.price()));
      total += product.price() * entry.getValue();
    }

    // 4. Enregistrement en PENDING
    // Crée une nouvelle commande
    Order order = new Order();

// Associe la commande au client
    order.setCustomerId(request.customerId());

// Enregistre la date et l'heure actuelles
    order.setCreatedAt(LocalDateTime.now());

// Ajoute la liste des articles à la commande
    order.setItems(items);

// Enregistre le montant total calculé
    order.setTotal(total);

// Définit le statut initial de la commande
    order.setStatus(OrderStatus.PENDING);

// Enregistre la commande dans la base de données
// La variable order récupère aussi son identifiant généré
    order = repository.save(order);

    // 5. Décrémentation du stock, produit par produit
    // Liste des articles dont le stock a déjà été diminué avec succès
    List<OrderItem> decreased = new ArrayList<>();

    // Mémorise l'identifiant du produit en cours de traitement
    Long currentProductId = null;
    try {
      // Parcourt tous les articles de la commande
      for (OrderItem item : items) {
        // Mémorise l'identifiant du produit actuel
        currentProductId = item.getProductId();
        // Demande au Product Service de diminuer son stock
        productClient.decreaseStock(
                item.getProductId(),
                item.getQuantity()
        );
        // Si l'appel réussit, ajoute l'article à la liste des stocks diminués
        decreased.add(item);
      }
    } catch (FeignException e) {
      // 6. Échec : compensation puis annulation de la commande
      compensate(decreased);
      boolean stockProblem = e instanceof FeignException.Conflict;
      String reason = stockProblem
              ? "stock insuffisant pour le produit " + currentProductId
              : "mise à jour du stock impossible pour le produit " + currentProductId;
      order.setStatus(OrderStatus.CANCELLED);
      // Enregistre la raison de l'annulation
      order.setFailureReason(reason);
      // Sauvegarde la commande annulée
      repository.save(order);
      // Construit un message contenant l'identifiant de la commande
      String message = "Commande " + order.getId() + " annulée : " + reason;
      if (stockProblem) { // Si l'échec correspond à un stock insuffisant
        throw new OrderFailedException(message);    // erreur 409        // 409
      }
      // Pour les autres erreurs de communication ou de mise à jour,
      // déclenche une erreur de disponibilité du service
      throw new ServiceUnavailableException(message);       // 503
    }

    // 7. Tout a réussi
    order.setStatus(OrderStatus.CONFIRMED);
    // Enregistre le nouveau statut dans la base de données
    return repository.save(order);
  }

  private void compensate(List<OrderItem> decreased) {
    for (OrderItem done : decreased) {
      try {
        // Demande au Product Service de restituer la quantité
        // précédemment retirée
        productClient.increaseStock(done.getProductId(), done.getQuantity());
      } catch (FeignException e) {

        // Si la restitution échoue, enregistre une alerte
        // dans les journaux de l'application
        log.error(
                "ALERTE : compensation impossible pour le produit {} (quantité {})",
                done.getProductId(),
                done.getQuantity());
      }
    }
  }

  private Customer checkCustomer(Long id) {
    try {

      // Demande au Customer Service de récupérer le client
      // correspondant à l'identifiant reçu
      return customerClient.getCustomer(id);
    } catch (FeignException.NotFound e) {
      // Si Customer Service retourne HTTP 404,
      // déclenche une exception personnalisée
      throw new CustomerNotFoundException(id);
    } catch (FeignException e) {

      // Si un autre problème de communication survient,
      // signale que Customer Service est indisponible
      throw new ServiceUnavailableException(
              "customer-service indisponible"
      );
    }
  }

  private Product fetchProduct(Long id) {
    try {

      // Appelle Product Service pour récupérer le produit
      return productClient.getProduct(id);

    } catch (FeignException.NotFound e) {
      // Si le produit n'existe pas, déclenche une exception
      throw new ProductNotFoundException(id);
    } catch (FeignException e) {
      // Si Product Service ne répond pas correctement,
      // signale son indisponibilité
      throw new ServiceUnavailableException(
              "product-service indisponible"
      );
    }
  }


  private void validate(OrderRequest request) {

    // Vérifie que la demande existe
    // et qu'un identifiant de client a été fourni
    if (request == null || request.customerId() == null) {

      throw new IllegalArgumentException(
              "Le client est obligatoire"
      );
    }

    // Vérifie que la liste des articles existe
    // et qu'elle contient au moins un article
    if (request.items() == null || request.items().isEmpty()) {

      throw new IllegalArgumentException(
              "La commande doit contenir au moins un article"
      );
    }

    // Parcourt tous les articles demandés
    for (ItemRequest item : request.items()) {

      // Vérifie que l'identifiant du produit existe
      // et que la quantité demandée est strictement positive
      if (item.productId() == null || item.quantity() <= 0) {

        throw new IllegalArgumentException(
                "Article invalide : produit et quantité > 0 obligatoires"
        );
      }
    }
  }

}
