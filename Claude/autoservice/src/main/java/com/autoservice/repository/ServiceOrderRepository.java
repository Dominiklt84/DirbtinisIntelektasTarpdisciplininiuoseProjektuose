package com.autoservice.repository;

import com.autoservice.entity.OrderStatus;
import com.autoservice.entity.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    List<ServiceOrder> findByVehicleId(Long vehicleId);
    List<ServiceOrder> findByStatus(OrderStatus status);
}
