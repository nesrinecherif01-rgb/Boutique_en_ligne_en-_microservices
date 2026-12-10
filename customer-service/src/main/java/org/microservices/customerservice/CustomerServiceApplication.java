package org.microservices.customerservice;

import org.microservices.customerservice.model.Customer;
import org.microservices.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication // regroupe trois fonctionnalites: @configuration,@EnableAutoConfiguration, @ ComponentScan
public class CustomerServiceApplication {

  public static void main(String[] args) {

    SpringApplication.run(
            CustomerServiceApplication.class, args
    );
  }

  @Bean
  CommandLineRunner initCustomers(CustomerRepository repository) {
    return args -> {
      if (repository.count() == 0) {
        repository.save(
                new Customer("Amine", "amine@example.test")
        );
        repository.save(
                new Customer("Sarah", "sarah@example.test")
        );
        repository.save(
                new Customer("Nadia", "nadia@example.test")
        );
      }
    };
  }
}
