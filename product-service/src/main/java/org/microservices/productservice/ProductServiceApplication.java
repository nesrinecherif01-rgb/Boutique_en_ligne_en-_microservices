package org.microservices.productservice;

import org.microservices.productservice.model.Product;
import org.microservices.productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProductServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(ProductServiceApplication.class, args);
  }

  @Bean
  CommandLineRunner initProducts(ProductRepository repository) {
    return args -> {
      if (repository.count() == 0) { // verifie si la table de produits est vide
       //Ajouter un clavier mecanique avec 10 inites en stock
        repository.save(new Product(
                "Clavier mécanique",
                "Clavier AZERTY",
                8500,
                10)
        );
        //Ajoute une souris sans fil avec 2 unites en stocke
        repository.save(new Product(
                "Souris sans fil",
                "Souris optique",
                2900,
                2)
        );
        //Ajoute un ecran avec un stock initial de 0
        repository.save(new Product(
                "Écran 24 pouces",
                "Full HD",
                32000,
                0)
        );
        //ajoute un casque audio avec 25 inites en stock
        repository.save(new Product(
                "Casque audio",
                "Avec micro",
                6500,
                25)
        );
      }
    };
  }
}
