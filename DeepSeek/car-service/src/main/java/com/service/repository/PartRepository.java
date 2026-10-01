package com.service.repository;

import com.service.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface PartRepository extends JpaRepository<Part, Long> {
    Optional<Part> findByPartNumber(String partNumber);
    List<Part> findByActiveTrue();
    List<Part> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    @Query("SELECT p FROM Part p WHERE p.stockQuantity <= p.minStockLevel AND p.active = true")
    List<Part> findLowStockParts();
}