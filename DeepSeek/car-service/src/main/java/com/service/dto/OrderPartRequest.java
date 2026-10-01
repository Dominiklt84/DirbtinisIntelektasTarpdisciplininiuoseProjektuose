package com.service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderPartRequest {
    @NotNull private Long partId;
    @NotNull private Integer quantity;
    private String notes;
}