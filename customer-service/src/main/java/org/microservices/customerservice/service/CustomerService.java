package org.microservices.customerservice.service;

import java.util.List;
import org.microservices.customerservice.exception.CustomerNotFoundException;
import org.microservices.customerservice.model.Customer;
import org.microservices.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service //indique à Spring que cette classe est une classe de service
public class CustomerService {

  private final CustomerRepository repository;

  public CustomerService(CustomerRepository repository) {

    this.repository = repository;
  }

  public List<Customer> findAll() { //List<Customer> : la méthode retourne une liste d'objets Customer.

    return repository.findAll(); // repository.findAll() : demande au Repository de récupérer tous les enregistrements
  }

  public Customer findById(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new CustomerNotFoundException(id));
  }

  public Customer create(Customer customer) {
    validate(customer);
    customer.setId(null);          // force la création d'un nouvel enregistrement au lieu de modifier un client existant
    return repository.save(customer); //La méthode retourne ensuite l'objet enregistré, avec son identifiant généré automatiquement.
  }

  public Customer update(Long id, Customer data) {
    Customer customer = findById(id); //recherche le client numéro id
    validate(data);//vérifie les nouvelles informations
    customer.setName(data.getName());// mettre a jour les attributs
    customer.setEmail(data.getEmail());
    customer.setPhone(data.getPhone());
    customer.setAddress(data.getAddress());
    return repository.save(customer);// enregistre les modifications
  }

  public void delete(Long id) { // void: effectue l'operation de suppression sans retourner d'objet customer
    if (!repository.existsById(id)) {
      throw new CustomerNotFoundException(id);
    }
    repository.deleteById(id);
  }

  public List<Customer> search(String name) {
    if (name == null || name.trim().length() < 3) {
      throw new IllegalArgumentException("Saisir au moins 3 caractères");
    }
    return repository.findByNameContainingIgnoreCase(name.trim());// le repository effectue la recherche
  }

  private void validate(Customer customer) {
    if (customer.getName() == null || customer.getName().isBlank()) {
      throw new IllegalArgumentException("Le nom du client est obligatoire");
    }
    if (customer.getEmail() == null || !customer.getEmail().contains("@")) {
      throw new IllegalArgumentException("L'email du client est invalide");
    }
  }
}
