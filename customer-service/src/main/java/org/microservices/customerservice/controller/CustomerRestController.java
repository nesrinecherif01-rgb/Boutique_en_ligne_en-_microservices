package org.microservices.customerservice.controller;

import java.util.List;
import org.microservices.customerservice.model.Customer;
import org.microservices.customerservice.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController //indique à Spring que cette classe est un contrôleur REST
@RequestMapping("/customers") //définit le chemin commun de toutes les routes de ce Controller
public class CustomerRestController {

  private final CustomerService service; // spring injecte automatiquement CustomerService dans le controller

  public CustomerRestController(CustomerService service) {

    this.service = service;
  }

  @GetMapping // Recuperer tous les clients
  public List<Customer> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}") // recuperer un client par ID
  public Customer findById(@PathVariable("id") Long id) { // @pathVariable : recuperer une valeur presente directement dans l'url

    return service.findById(id);
  }

  @GetMapping("/search") // rechercher par nom
  public List<Customer> search(@RequestParam("name") String name) { //@RequestParm: recuperer une valeur dans les parametres de la requete

    return service.search(name);
  }

  @PostMapping //ajouter un client
  public ResponseEntity<Customer> create(@RequestBody Customer customer) { //RequestBody:permet de recuperer les donnees envoyees dans le coprs de la requete
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(customer));
  }

  @PutMapping("/{id}") // modifier un client
  public Customer update(@PathVariable("id") Long id, @RequestBody Customer data) {

    return service.update(id, data);
  }

  @DeleteMapping("/{id}") // supprimer un client
  public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
