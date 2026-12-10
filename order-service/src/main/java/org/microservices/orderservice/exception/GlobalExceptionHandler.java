package org.microservices.orderservice.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler({OrderNotFoundException.class, CustomerNotFoundException.class,
      ProductNotFoundException.class})
  public ResponseEntity<Map<String, String>> notFound(RuntimeException e) {
    return build(HttpStatus.NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
    return build(HttpStatus.BAD_REQUEST, e.getMessage());
  }

  @ExceptionHandler({InsufficientStockException.class, OrderFailedException.class})
  public ResponseEntity<Map<String, String>> conflict(RuntimeException e) {
    return build(HttpStatus.CONFLICT, e.getMessage());
  }

  @ExceptionHandler(ServiceUnavailableException.class)
  public ResponseEntity<Map<String, String>> unavailable(RuntimeException e) {
    return build(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
  }

  private ResponseEntity<Map<String, String>> build(HttpStatus status, String message) {
    return ResponseEntity.status(status).body(Map.of("error", message));
  }
}
