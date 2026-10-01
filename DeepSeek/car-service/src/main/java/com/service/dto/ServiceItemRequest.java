package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ServiceItemRequest {
    private String code;
    @NotBlank private String name;
    private String description;
    @NotNull private BigDecimal price;
    private BigDecimal estimatedHours;
    private String category;
    private Boolean active;
}