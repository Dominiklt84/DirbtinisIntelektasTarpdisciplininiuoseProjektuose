package com.service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ServiceOrderRequest {
    @NotNull
    private Long carId;
    private String description;
    private String status;
}