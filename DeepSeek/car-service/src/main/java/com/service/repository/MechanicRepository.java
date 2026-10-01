package com.service.repository;

import com.service.entity.Mechanic;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MechanicRepository extends JpaRepository<Mechanic, Long> {
    List<Mechanic> findByActiveTrue();
    List<Mechanic> findBySpecializationContainingIgnoreCaseAndActiveTrue(String specialization);
}