package com.service.dto;

import lombok.*;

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
}