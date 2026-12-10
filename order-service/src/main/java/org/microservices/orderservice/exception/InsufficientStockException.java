package org.microservices.orderservice.exception;

public class InsufficientStockException extends RuntimeException {
  public InsufficientStockException(Long productId) {
    super("Stock insuffisant pour le produit : " + productId);
  }
}
