package org.microservices.gatewayservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// Indique que cette classe est le point de départ de l'application.
// Active également la configuration automatique de Spring Boot.
@SpringBootApplication
public class GatewayServiceApplication {
  // point d'entree principale de l'application
  public static void main(String[] args) {
    // Demarre l'application Gatway avec spring Boott
    SpringApplication.run(GatewayServiceApplication.class, args);
  }
}
