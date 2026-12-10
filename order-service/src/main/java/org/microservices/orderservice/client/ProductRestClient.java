package org.microservices.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
// Déclare le client destiné à communiquer avec Product Service
@FeignClient(name = "product-service")
public interface ProductRestClient {

  //Recuperer un produit
  //Appelle GET /products/{id}
  @GetMapping("/products/{id}")
  Product getProduct(@PathVariable("id") Long id);

  //Diminuer le stock
  // Appelle PUT /products/{id}/decrease-stock?quantity=...
  @PutMapping("/products/{id}/decrease-stock")
  void decreaseStock(
          @PathVariable("id") Long id,
          @RequestParam("quantity") int quantity
  );
  // Appelle PUT /products/{id}/increase-stock?quantity=...
  @PutMapping("/products/{id}/increase-stock")
  void increaseStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}
