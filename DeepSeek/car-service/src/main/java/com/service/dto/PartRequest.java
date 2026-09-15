package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PartRequest {
    @NotBlank
    private String name;
    private String partNumber;
    @NotNull
    private BigDecimal price;
    private Integer stockQuantity;
}