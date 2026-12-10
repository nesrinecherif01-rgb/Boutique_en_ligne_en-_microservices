package org.microservices.orderservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Représentation simplifiée d'un produit
// provenant du Product Service
@JsonIgnoreProperties(ignoreUnknown = true)
public record Product(
        Long id,
        String name,
        double price,
        int stockQuantity)
{ }
