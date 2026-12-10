package org.microservices.customerservice.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // centraliser la gestion des exceptions de tous les Controllers de l'application
public class GlobalExceptionHandler {

  @ExceptionHandler(CustomerNotFoundException.class) // @ExceptionHandler: indique a spring quelle methode doit traiter une exception particuliere
  public ResponseEntity<Map<String, String>> notFound(RuntimeException e) {
    return build(HttpStatus.NOT_FOUND, e.getMessage()); //e.getMessage(): permet de recuperer le message associe a l'exception

  }

  @ExceptionHandler(IllegalArgumentException.class) // gerer les erreurs liees aux arguments incorrects (400 Bad Request)
  public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
    return build(HttpStatus.BAD_REQUEST, e.getMessage());
  }

  private ResponseEntity<Map<String, String>> build( //methode prive permet d'eviter de repeter le meme code dans differentes methodes de gestion des exceptions
          HttpStatus status, String message) {
    return ResponseEntity
            .status(status) // le code http a retourner
            .body(Map.of("error", message)); // le message expliquant l'erreur
  }
}
