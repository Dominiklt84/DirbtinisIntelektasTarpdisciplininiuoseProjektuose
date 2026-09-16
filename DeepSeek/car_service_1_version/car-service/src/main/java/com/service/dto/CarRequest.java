package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CarRequest {
    @NotNull
    private Long customerId;
    @NotBlank
    private String make;
    @NotBlank
    private String model;
    private Integer year;
    @NotBlank
    private String licensePlate;
    private String vin;
}