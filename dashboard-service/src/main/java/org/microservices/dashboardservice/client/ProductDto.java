package org.microservices.dashboardservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(Long id, String name, double price, int stockQuantity) { }
