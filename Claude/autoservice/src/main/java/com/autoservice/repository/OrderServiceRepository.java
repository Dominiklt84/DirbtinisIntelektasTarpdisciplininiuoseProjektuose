package com.autoservice.repository;

import com.autoservice.entity.OrderService;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderServiceRepository extends JpaRepository<OrderService, Long> {
    List<OrderService> findByOrderId(Long orderId);
}
