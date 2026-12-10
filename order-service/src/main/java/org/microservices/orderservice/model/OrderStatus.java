package org.microservices.orderservice.model;

// Énumération des différents états possibles d'une commande
public enum OrderStatus {
  // Commande enregistrée, mais pas encore confirmée
  PENDING,
  // Commande traitée avec succès
  CONFIRMED,
  // Commande annulée à la suite d'un échec
  CANCELLED
}
