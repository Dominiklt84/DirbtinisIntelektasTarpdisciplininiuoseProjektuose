package com.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PartResponse {
    private Long id;
    private String name;
    private String partNumber;
    private BigDecimal price;
    private Integer stockQuantity;
}