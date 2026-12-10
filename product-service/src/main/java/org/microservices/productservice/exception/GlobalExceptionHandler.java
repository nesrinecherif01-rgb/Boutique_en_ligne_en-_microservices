package org.microservices.productservice.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
// Indique que cette classe intercepte les exceptions
// provenant des contrôleurs REST
@RestControllerAdvice
public class GlobalExceptionHandler {
  //Intercepte les erreurs de type ProductNotFoundException
  @ExceptionHandler(ProductNotFoundException.class)
  public ResponseEntity<Map<String, String>> notFound(RuntimeException e) {
    //Retourne Http 404 not found avec le message de l'erreur
    return build(HttpStatus.NOT_FOUND, e.getMessage());
  }
  // Intercepte les erreurs de validation des données
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
    return build(HttpStatus.BAD_REQUEST, e.getMessage());
  }
  // Intercepte les erreurs de stock insuffisant
  @ExceptionHandler(InsufficientStockException.class)
  public ResponseEntity<Map<String, String>> conflict(RuntimeException e) {
    //Retourne Http 409 CONFLICT
    return build(HttpStatus.CONFLICT, e.getMessage());
  }

  private ResponseEntity<Map<String, String>> build(
          HttpStatus status, String message) {

    return ResponseEntity.status(status).body(Map.of("error", message));
  }
}
