package org.microservices.orderservice.exception;

public class CustomerNotFoundException extends RuntimeException {
  public CustomerNotFoundException(Long id) {
    super("Client introuvable : " + id);
  }
}
