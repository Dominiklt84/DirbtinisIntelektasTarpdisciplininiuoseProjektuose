package com.autoservice.repository;

import com.autoservice.entity.OrderStatus;
import com.autoservice.entity.ServiceOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

    @Override
    @EntityGraph(attributePaths = {"vehicle", "employee"})
    List<ServiceOrder> findAll();

    @Override
    @EntityGraph(attributePaths = {"vehicle", "employee", "orderParts", "orderServices"})
    Optional<ServiceOrder> findById(Long id);

    @EntityGraph(attributePaths = {"vehicle", "employee"})
    List<ServiceOrder> findByVehicleId(Long vehicleId);

    @EntityGraph(attributePaths = {"vehicle", "employee"})
    List<ServiceOrder> findByStatus(OrderStatus status);

    @EntityGraph(attributePaths = {"vehicle", "employee"})
    List<ServiceOrder> findByEmployeeId(Long employeeId);

    @EntityGraph(attributePaths = {"vehicle", "employee"})
    List<ServiceOrder> findByVehicleClientId(Long clientId);

    boolean existsByVehicleId(Long vehicleId);
}
