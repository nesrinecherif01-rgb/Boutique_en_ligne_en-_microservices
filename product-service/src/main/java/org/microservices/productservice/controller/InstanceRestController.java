package org.microservices.productservice.controller;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;// indiquer que cette classe est un controleur REST

@RestController // tronsformer la classe en controleur REST
public class InstanceRestController {

  private final Environment environment; // Objet permettant de récupérer les propriétés de l'application

  public InstanceRestController(Environment environment) { // Injection par constructeur de l'objet Environment

    this.environment = environment;
  }
  // Déclare une route accessible avec une requête HTTP GET
  // URL : /products/instance
  @GetMapping("/products/instance")
  public String instance() {
    return "product-service sur le port " + environment.getProperty("local.server.port");
  }
}
