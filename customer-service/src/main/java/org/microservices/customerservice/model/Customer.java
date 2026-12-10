package org.microservices.customerservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity //JPA va associer cette classe à une table appelée customer
public class Customer {

  @Id // primary key
  @GeneratedValue(strategy = GenerationType.IDENTITY) //Elle indique que l'identifiant est généré automatiquement par la base de données.
  private Long id;
  private String name;
  private String email;
  private String phone;
  private String address;

  public Customer() { }   // requis par JPA et par Jackson

  public Customer(String name, String email) { //Il permet de créer directement un client en fournissant son nom et son email.
    this.name = name;
    this.email = email;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }
}
