package com.service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "supplier_parts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierPart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "part_id", nullable = false)
    private Part part;

    @Column(name = "supplier_part_number", length = 50)
    private String supplierPartNumber;

    @Column(name = "lead_time_days")
    private Integer leadTimeDays;

    @Column(name = "supplier_price", precision = 10, scale = 2)
    private BigDecimal supplierPrice;
}