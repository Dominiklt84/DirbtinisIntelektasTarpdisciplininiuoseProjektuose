package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PartRequest {
    @NotBlank private String partNumber;
    @NotBlank private String name;
    private String description;
    private String manufacturer;
    private String category;
    private BigDecimal purchasePrice;
    @NotNull private BigDecimal sellPrice;
    private Integer stockQuantity;
    private Integer minStockLevel;
    private String location;
    private Boolean active;
}