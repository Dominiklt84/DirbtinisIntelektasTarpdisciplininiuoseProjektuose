package com.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CarResponse {
    private Long id;
    private Long customerId;
    private String customerFullName;
    private String make;
    private String model;
    private Integer year;
    private String licensePlate;
    private String vin;
    private String engineType;
    private BigDecimal engineVolume;
    private Integer mileage;
    private String color;
    private String notes;
}