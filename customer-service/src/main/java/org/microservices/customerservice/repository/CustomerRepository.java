package org.microservices.customerservice.repository;

import java.util.List;
import org.microservices.customerservice.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

  List<Customer> findByNameContainingIgnoreCase(String name);
}
