package com.service.repository;

import com.service.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByCustomerId(Long customerId);
    Optional<Car> findByLicensePlate(String licensePlate);
}