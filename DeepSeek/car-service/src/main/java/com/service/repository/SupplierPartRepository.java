package com.service.repository;

import com.service.entity.SupplierPart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierPartRepository extends JpaRepository<SupplierPart, Long> {
    List<SupplierPart> findBySupplierId(Long supplierId);
    List<SupplierPart> findByPartId(Long partId);
}