package org.microservices.productservice.repository;

import org.microservices.productservice.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
// Hérite des opérations CRUD pour l'entité Product
// et utilise Long comme type de l'identifiant
public interface ProductRepository extends JpaRepository<Product, Long> {
  // Diminue le stock si le produit existe
  // et si la quantité disponible est suffisante
  @Modifying
  @Transactional
  @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity - :qty "
       + "WHERE p.id = :id AND p.stockQuantity >= :qty")
  int decreaseStock(@Param("id") Long id, @Param("qty") int qty);
  // Augmenter le stock du produit correspondant a l'identifiant
  @Modifying
  @Transactional
  @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity + :qty WHERE p.id = :id")
  int increaseStock(@Param("id") Long id, @Param("qty") int qty);
}

