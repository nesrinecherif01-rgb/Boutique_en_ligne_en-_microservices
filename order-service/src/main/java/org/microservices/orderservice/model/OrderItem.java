package org.microservices.orderservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // Représente un article appartenant à une commande
public class OrderItem {

  @Id // identifiant unique de l'article
  @GeneratedValue(strategy = GenerationType.IDENTITY) //Generation automatique de l'identifiant
  private Long id;
  private Long productId;     // simple référence vers product-service
  private int quantity;// Nombre d'unite commandees
  private double unitPrice;   // prix figé au moment de la commande

  public OrderItem() { }  // Constructeur vide nécessaire pour JPA
  // Constructeur pour créer un article avec ses informations
  public OrderItem(Long productId, int quantity, double unitPrice) {
    this.productId = productId;
    this.quantity = quantity;
    this.unitPrice = unitPrice;
  }

  public Long getId() { // retourne l'identifiant de l'article
    return id;
  }
  public void setId(Long id) {
    this.id = id;
  }
  public Long getProductId() { // Retourne l'identifiant du produit
    return productId;
  }
  public void setProductId(Long productId) {
    this.productId = productId;
  }
  public int getQuantity() {
    return quantity;
  }
  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }
  public double getUnitPrice() {
    return unitPrice;
  }
  public void setUnitPrice(double unitPrice) {
    this.unitPrice = unitPrice;
  }
}
