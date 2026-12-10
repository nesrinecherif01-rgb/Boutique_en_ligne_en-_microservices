package org.microservices.orderservice.dto;

import java.util.List;
// Représente les informations nécessaires
// pour demander la création d'une commande
public record OrderRequest(
        Long customerId,// Identifiant du client
        List<ItemRequest> items // Liste des produits et quantités demandés
) { }
