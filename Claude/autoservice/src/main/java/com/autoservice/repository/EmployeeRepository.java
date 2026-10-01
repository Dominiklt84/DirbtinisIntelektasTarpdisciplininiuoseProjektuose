package com.autoservice.repository;

import com.autoservice.entity.Employee;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Override
    @EntityGraph(attributePaths = {"serviceTypes"})
    List<Employee> findAll();

    @Override
    @EntityGraph(attributePaths = {"serviceTypes"})
    Optional<Employee> findById(Long id);

    @EntityGraph(attributePaths = {"serviceTypes"})
    List<Employee> findByActiveTrue();

    /** Darbuotojai, galintys atlikti nurodytą paslaugą. */
    @EntityGraph(attributePaths = {"serviceTypes"})
    List<Employee> findByServiceTypesIdAndActiveTrue(Long serviceTypeId);
}
