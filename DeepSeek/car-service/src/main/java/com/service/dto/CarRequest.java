package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CarRequest {
    @NotNull private Long customerId;
    @NotBlank private String make;
    @NotBlank private String model;
    private Integer year;
    @NotBlank private String licensePlate;
    private String vin;
    private String engineType;
    private BigDecimal engineVolume;
    private Integer mileage;
    private String color;
    private String notes;
}