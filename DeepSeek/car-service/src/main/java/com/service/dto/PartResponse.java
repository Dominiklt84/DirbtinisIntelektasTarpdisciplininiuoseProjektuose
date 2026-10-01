package com.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PartResponse {
    private Long id;
    private String partNumber;
    private String name;
    private String description;
    private String manufacturer;
    private String category;
    private BigDecimal purchasePrice;
    private BigDecimal sellPrice;
    private Integer stockQuantity;
    private Integer minStockLevel;
    private String location;
    private Boolean active;
}