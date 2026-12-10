package org.microservices.productservice.controller;

import java.util.List; // permet d'utiliser une liste de produit
import org.microservices.productservice.model.Product;// importer la classe qui represente un produit
import org.microservices.productservice.service.ProductService;// la classe qui contient la logique metier
// Permet de definir les codes http et les reponses http
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
//Importer les annotations des controleurs REST
import org.springframework.web.bind.annotation.*;

@RestController // controllleur REST
@RequestMapping("/products") // Toutes les routes de cette classe commencent par /products
public class ProductRestController {

  private final ProductService service;
  // Injection du ProductService par constructeur
  public ProductRestController(ProductService service) {

    this.service = service;
  }
  //Recuperer tous les produits
  @GetMapping
  public List<Product> findAll() {

    return service.findAll();// demander au sevice de recuperer tous les produits
  }
  //Recuperer un produit par son identifiant
  @GetMapping("/{id}")
  public Product findById(@PathVariable("id") Long id) {

    return service.findById(id);// Recuperer le produit correspondant a l'identifiant
  }
  // Ajouter un nouveau Produit
  @PostMapping
  public ResponseEntity<Product> create(
          @RequestBody Product product) {
    // appeler service pour creer le produit
    //retourne le code HTTP 201 CREATED avec le produit cree
    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(service.create(product));
  }
  // modifier un produit
  @PutMapping("/{id}")
  public Product update(@PathVariable("id") Long id,
                        @RequestBody Product data) { //@RequestBody: Convertit le JSON recu en objet Java
    // transmet l'identifiant et les nouvelles donnees au service
    return service.update(id, data);
  }
  // Supprimer un produit
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
          @PathVariable("id") Long id) {
    //Demander au service de supprimer le produit
    service.delete(id);
    // Retourne HTTP 204 NO CONTENT : suppression effectuée,
    // sans contenu dans la réponse
    return ResponseEntity.noContent().build(); //ResponseEntity: permet de controller la reponse HTTP:code statut, en-tetes et corps de la reponse
  }
  //Diminuer le STOCK d'un produit
  @PutMapping("/{id}/decrease-stock")
  public void decreaseStock(
          @PathVariable("id") Long id,
          @RequestParam("quantity") int quantity) {
    service.decreaseStock(id, quantity);
  }
  // Augmenter le STOCK d'un produit
  @PutMapping("/{id}/increase-stock")
  public void increaseStock(
          @PathVariable("id") Long id, //@RequestParam: Récupère une valeur présente dans l'URL
          @RequestParam("quantity") int quantity) {//@RequestParam: Récupère un paramètre après le ? dans l'URL
    service.increaseStock(id, quantity);
  }
}
