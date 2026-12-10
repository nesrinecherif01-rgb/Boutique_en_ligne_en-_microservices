package org.microservices.orderservice.repository;

import java.util.List;
import org.microservices.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

// Interface d'accès aux données des commandes
// Order : entité gérée
// Long : type de la clé primaire
public interface OrderRepository extends JpaRepository<Order, Long> {

  // Recherche toutes les commandes associées à un client
  // Spring Data JPA génère automatiquement la requête
  List<Order> findByCustomerId(Long customerId);
}
