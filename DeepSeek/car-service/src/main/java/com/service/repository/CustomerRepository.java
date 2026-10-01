package com.service.repository;

import com.service.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findAllByDeletedAtIsNull();
    Optional<Customer> findByIdAndDeletedAtIsNull(Long id);
    Optional<Customer> findByEmailAndDeletedAtIsNull(String email);
    List<Customer> findByLastNameContainingIgnoreCaseAndDeletedAtIsNull(String lastName);
}