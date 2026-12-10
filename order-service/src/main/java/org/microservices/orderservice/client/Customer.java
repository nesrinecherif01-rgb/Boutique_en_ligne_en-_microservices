package org.microservices.orderservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Indique à Jackson d'ignorer les champs supplémentaires
// reçus dans la réponse JSON
@JsonIgnoreProperties(ignoreUnknown = true)
public record Customer( // Représentation simplifiée d'un client provenant du Customer Service
        Long id,
        String name,
        String email
) { }
