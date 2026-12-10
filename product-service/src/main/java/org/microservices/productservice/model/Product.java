package org.microservices.productservice.model;
// Importer les annotations JPA pour la persistance
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// Indique que cette classe représente une entité persistante
// Elle sera associée à une table dans la base de données
@Entity
public class Product {

  @Id // cle primaire
  @GeneratedValue(strategy = GenerationType.IDENTITY )//Demande à la base de données de générer automatiquement l'identifiant
  private Long id;
  private String name;
  private String description;
  private double price;
  private int stockQuantity;

  public Product() { }// Constructeur sans parametres necessaire notamment pour JPA

  public Product(String name, String description, double price, int stockQuantity) {
    this.name = name;
    this.description = description;
    this.price = price;
    this.stockQuantity = stockQuantity;
  }

  public Long getId() { return id; }
  //Modifie l'identifiant du produit
  public void setId(Long id) {
    this.id = id;
  }
  // Retourne le nom du produit
  public String getName() {
    return name;
  }
  // modifie le nom du produit
  public void setName(String name) {
    this.name = name;
  }
  // Retourne la descripotion du produit
  public String getDescription() {
    return description;
  }
  //modifie la description du produit
  public void setDescription(String description) {
    this.description = description;
  }
  // Retourne le prix du produit
  public double getPrice() {
    return price;
  }
  // Modifie le prix du produit
  public void setPrice(double price) {
    this.price = price;
  }
  // Retourne la quantite disponible
  public int getStockQuantity() {
    return stockQuantity;
  }
  // Modifie la quantite disponible
  public void setStockQuantity(int stockQuantity) {
    this.stockQuantity = stockQuantity;
  }
}
