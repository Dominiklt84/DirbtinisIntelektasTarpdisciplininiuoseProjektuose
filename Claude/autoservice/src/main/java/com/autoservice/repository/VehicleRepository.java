package com.autoservice.repository;

import com.autoservice.entity.Vehicle;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    @Override
    @EntityGraph(attributePaths = {"client"})
    List<Vehicle> findAll();

    @Override
    @EntityGraph(attributePaths = {"client"})
    Optional<Vehicle> findById(Long id);

    @EntityGraph(attributePaths = {"client"})
    List<Vehicle> findByClientId(Long clientId);

    @EntityGraph(attributePaths = {"client"})
    List<Vehicle> findByActiveTrue();

    Optional<Vehicle> findByLicensePlate(String licensePlate);
    Optional<Vehicle> findByVin(String vin);
}
