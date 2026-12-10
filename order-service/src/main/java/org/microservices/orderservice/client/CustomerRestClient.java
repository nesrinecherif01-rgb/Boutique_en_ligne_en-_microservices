package org.microservices.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Déclare un client HTTP associé au Customer Service
@FeignClient(name = "customer-service")
public interface CustomerRestClient {

  // Lorsque cette méthode est appelée,
  // Feign envoie une requête GET vers :
  // /customers/{id}
  @GetMapping("/customers/{id}")
  Customer getCustomer(@PathVariable("id") Long id);
}
