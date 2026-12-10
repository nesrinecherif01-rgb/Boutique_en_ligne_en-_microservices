package org.microservices.orderservice.exception;

public class OrderNotFoundException extends RuntimeException {
  public OrderNotFoundException(Long id) {
    super("Commande introuvable : " + id);
  }
}
