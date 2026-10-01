package com.autoservice.repository;

import com.autoservice.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PartRepository extends JpaRepository<Part, Long> {
    List<Part> findByActiveTrue();

    /** Dalys, kurių likutis nukritęs iki minimalaus lygio ar žemiau. */
    @Query("SELECT p FROM Part p WHERE p.active = true AND p.quantityInStock <= p.minStockLevel")
    List<Part> findLowStock();
}
