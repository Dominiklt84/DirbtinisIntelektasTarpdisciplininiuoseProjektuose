package com.service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MechanicResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String specialization;
    private String phone;
    private BigDecimal hourlyRate;
    private LocalDate hireDate;
    private LocalDate fireDate;
    private Boolean active;
}