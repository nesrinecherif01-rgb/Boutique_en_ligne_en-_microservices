package org.microservices.orderservice.dto; // Data Transfer Object(un objet de transfert de données)

// Représente un article demandé dans une commande
public record ItemRequest(
        Long productId,// Identifiant du produit à commander
        int quantity)// Quantité souhaitée par le client
{ }
