package org.microservices.orderservice.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity // Indique que cette classe est une entité JPA

// Utilise explicitement le nom "orders" pour la table SQL
// afin d'éviter le mot réservé ORDER
@Table(name = "orders")      // ORDER est un mot réservé SQL
public class Order {

  @Id // Identifiant unique de la commande

  // Identifiant généré automatiquement par la base de données
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Identifiant du client qui a passé la commande
  // Il s'agit d'une référence logique vers Customer Service
  private Long customerId;    // simple référence vers customer-service
  private LocalDateTime createdAt;
  private double total; // montant total


  // Statut de la commande : PENDING, CONFIRMED ou CANCELLED
  // EnumType.STRING stocke le nom du statut dans la base
  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  // Motif expliquant pourquoi une commande a été annulée
  private String failureReason;

  // Relation : une commande peut contenir plusieurs articles
  @OneToMany(
          cascade = CascadeType.ALL,
          orphanRemoval = true
  )
  // Ajoute une colonne order_id dans la table des articles
  // pour identifier la commande à laquelle chaque article appartient
  @JoinColumn(name = "order_id")
  private List<OrderItem> items = new ArrayList<>();

  public Order() { } // Constructeur sans parametres necessaire pour JPA

  public Long getId() { //Retourne l'identifiant de la commande
    return id;
  }
  public void setId(Long id) { //Modifier l'identifiant
    this.id = id;
  }
  public Long getCustomerId() { // Retourne l'identifiant du client
    return customerId;
  }
  public void setCustomerId(Long customerId) { // Modifie l'identifiant du client
    this.customerId = customerId;
  }
  public LocalDateTime getCreatedAt() { // Retourne la date de creation
    return createdAt;
  }
  public void setCreatedAt(LocalDateTime createdAt) { // Modifie la date de création
    this.createdAt = createdAt;
  }
  public double getTotal() { //Retourne le montant total
    return total;
  }
  public void setTotal(double total) { //Modifie le montant total
    this.total = total;
  }
  public OrderStatus getStatus() { //Retourne le statut de la commande
    return status;
  }
  public void setStatus(OrderStatus status) { //modifie le statut
    this.status = status;
  }
  public String getFailureReason() { // Retourne la raison de l'echec
    return failureReason;
  }
  public void setFailureReason(String failureReason) { //Modifie la raison de l'echec
    this.failureReason = failureReason;
  }
  public List<OrderItem> getItems() { //Retourne la liste des articles de la commande
    return items;
  }
  public void setItems(List<OrderItem> items) { //Modifie la liste des articles
    this.items = items;
  }
}
