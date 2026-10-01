package com.service.repository;

import com.service.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByActiveTrue();
    Optional<ServiceItem> findByCode(String code);
    List<ServiceItem> findByCategoryAndActiveTrue(String category);
}