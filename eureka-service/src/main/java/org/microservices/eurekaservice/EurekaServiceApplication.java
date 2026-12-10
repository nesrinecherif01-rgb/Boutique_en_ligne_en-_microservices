package org.microservices.eurekaservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

// Indique que cette classe est la classe principale Spring Boot.
// Spring Boot configure automatiquement les composants nécessaires.
@SpringBootApplication

// Active le rôle de serveur Eureka.
// Cette application devient un annuaire des microservices.
@EnableEurekaServer
public class EurekaServiceApplication {
// Point d'entree de l'application Java
  public static void main(String[] args) {
    SpringApplication.run(EurekaServiceApplication.class, args);
  }
}
