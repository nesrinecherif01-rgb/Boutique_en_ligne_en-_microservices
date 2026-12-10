package org.microservices.productservice.exception;

public class ProductNotFoundException extends RuntimeException {
  // le constructeur recoit l'identifiant du produit recherche
  public ProductNotFoundException(Long id) {
    // Transmet un message explicatif à la classe RuntimeException
    super("Produit introuvable : " + id);
  }
}
