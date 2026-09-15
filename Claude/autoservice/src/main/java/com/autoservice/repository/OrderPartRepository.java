package com.autoservice.repository;

import com.autoservice.entity.OrderPart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderPartRepository extends JpaRepository<OrderPart, Long> {
    List<OrderPart> findByOrderId(Long orderId);
}
