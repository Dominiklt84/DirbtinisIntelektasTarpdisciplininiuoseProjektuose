package com.service.repository;

import com.service.entity.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    List<ServiceOrder> findByCarId(Long carId);
    List<ServiceOrder> findByStatus(String status);
}