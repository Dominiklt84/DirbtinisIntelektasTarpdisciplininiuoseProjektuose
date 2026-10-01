package com.autoservice.repository;

import com.autoservice.entity.Invoice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Override
    @EntityGraph(attributePaths = {"order", "payments"})
    List<Invoice> findAll();

    @Override
    @EntityGraph(attributePaths = {"order", "payments"})
    Optional<Invoice> findById(Long id);

    @EntityGraph(attributePaths = {"order", "payments"})
    Optional<Invoice> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);
}
