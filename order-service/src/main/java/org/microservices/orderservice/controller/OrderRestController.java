package org.microservices.orderservice.controller;

import java.util.List;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.model.Order;
import org.microservices.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // Déclare cette classe comme contrôleur REST
@RequestMapping("/orders")  // Toutes les routes commencent par /orders
public class OrderRestController {
  //Reference vers le service des commandes
  private final OrderService service;

  // Injection du OrderService par constructeur
  public OrderRestController(OrderService service) {

    this.service = service;
  }
  //Recuperer toutes les commandes
  @GetMapping
  public List<Order> findAll() {
    // Demande au service de retourner toutes les commandes
    return service.findAll();
  }
  //  RÉCUPÉRER UNE COMMANDE PAR SON ID
  @GetMapping("/{id}")
  public Order findById(@PathVariable("id") Long id) {
    // Recherche la commande correspondant à l'identifiant
    return service.findById(id);
  }
//RÉCUPÉRER LES COMMANDES D'UN CLIENT
  @GetMapping("/customer/{customerId}")
  public List<Order> findByCustomer(
          @PathVariable("customerId") Long customerId) {

    // Récupère toutes les commandes du client indiqué
    return service.findByCustomer(customerId);
  }
//CRÉER UNE NOUVELLE COMMANDE
  @PostMapping
  public ResponseEntity<Order> create(
          @RequestBody OrderRequest request) {

    // Transmet la demande au service pour créer la commande
    // Retourne HTTP 201 CREATED avec la commande créée
    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(service.createOrder(request));
  }
}
