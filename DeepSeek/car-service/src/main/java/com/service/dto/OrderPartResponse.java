package com.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderPartResponse {
    private Long id;
    private Long partId;
    private String partName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private String notes;
}