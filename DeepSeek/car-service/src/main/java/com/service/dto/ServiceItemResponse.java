package com.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceItemResponse {
    private Long id;
    private String code;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal estimatedHours;
    private String category;
    private Boolean active;
}