package org.microservices.productservice.service;

import java.util.List;
import org.microservices.productservice.exception.InsufficientStockException;
import org.microservices.productservice.exception.ProductNotFoundException;
import org.microservices.productservice.model.Product;
import org.microservices.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service // indique que cette classe contient la logique metier
public class ProductService {
  // Declare le repository utilise pour accceder aux produits
  private final ProductRepository repository;

  public ProductService(ProductRepository repository) {

    this.repository = repository;
  }
// Recuperer tous les produits
  public List<Product> findAll() {
    // Appelle le repository pour recuperer tous les produits
    return repository.findAll();
  }
// Rechercher un produit par son ID
  public Product findById(Long id) {
    //Recherche le produit par son identifiant
    //si le produit n'existe pas , une exception sera declenche
    return repository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
  }
// creer un nouveau produit
  public Product create(Product product) {
    //Verifie que les informations du produit sont correctes
    validate(product);

    //met l'identifiant a null pour forcer une nouvelle insertion
    product.setId(null);

    //Enregistre le nouveau produit dans la base de donness
    //et retourne le produit enregistre avec son identifiant
    return repository.save(product);
  }
// Modifier un produit existant
  public Product update(Long id, Product data) {

    // Recherche d'abord le produit existant
    // Si l'identifiant n'existe pas, une exception est déclenchée
    Product product = findById(id);

    //Verifie les nouvelles informations recus
    validate(data);

    // Remplacer le nom par la nouvelle valeur
    product.setName(data.getName());

    //Remplace la description
    product.setDescription(data.getDescription());

    //Remplace le prix
    product.setPrice(data.getPrice());

    //Remplace la quantite en stock
    product.setStockQuantity(data.getStockQuantity());
    // enregistre les modificatioons dans la base de donnees
    return repository.save(product);
  }
// Supprimer un produit
  public void delete(Long id) {
    if (!repository.existsById(id)) { //verifier si le produit existe dans la base de donness
      throw new ProductNotFoundException(id);
    }
    repository.deleteById(id);
  }
// Diminuer le stock
  public void decreaseStock(Long id, int quantity) {

    checkQuantity(quantity); // Verifie que la quantite demandee est strictement positive
    if (!repository.existsById(id)) {
      throw new ProductNotFoundException(id);
    }
    // Appelle la requête personnalisée du repository
    // La variable updated contient le nombre de lignes modifiées
    int updated = repository.decreaseStock(id, quantity);
    // Si aucune ligne n'a été modifiée,
    // cela signifie que le stock était insuffisant

    if (updated == 0) {
      throw new InsufficientStockException(id);   // -> HTTP 409
    }
  }
//Augmenter le stock
  public void increaseStock(Long id, int quantity) {
    checkQuantity(quantity);
    // Demande au repository d'augmenter le stock
    int updated = repository.increaseStock(id, quantity);

    // Si aucune ligne n'a été modifiée,
    // le produit n'existe probablement pas
    if (updated == 0) {
      // Déclenche une exception de produit introuvable
      throw new ProductNotFoundException(id);
    }
  }
// Validation des informations du produit
  private void validate(Product product) {
    //Verifie que le nom n'est ni null ni vide
    if (product.getName() == null || product.getName().isBlank()) {
      //signale une erreur si le nom est absent
      throw new IllegalArgumentException("Le nom du produit est obligatoire");
    }
    // Verifie que le prix est strictement positif
    if (product.getPrice() <= 0) {
      // Signale une erreur si le prix est invalide
      throw new IllegalArgumentException(
              "Le prix doit être strictement positif");
    }
    // Verifie que la quantite en stocke n'est pas negative
    if (product.getStockQuantity() < 0) {
      //signale une erreur si le stock est negatif
      throw new IllegalArgumentException(
              "Le stock ne peut pas être négatif");
    }
  }
// Verification de la quantite demande
  private void checkQuantity(int quantity) {

    //Une quantite nulle ou negative n'est pas autorisee
    if (quantity <= 0) {
      throw new IllegalArgumentException("La quantité doit être strictement positive");
    }
  }
}
