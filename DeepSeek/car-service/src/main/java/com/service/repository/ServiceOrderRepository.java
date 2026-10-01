package com.service.repository;

import com.service.entity.ServiceOrder;
import com.service.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    List<ServiceOrder> findByCarId(Long carId);
    List<ServiceOrder> findByStatus(OrderStatus status);
    Optional<ServiceOrder> findByOrderNumber(String orderNumber);
    boolean existsByOrderNumber(String orderNumber);
}