package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MechanicRequest {
    private Long userId;
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String specialization;
    private String phone;
    private BigDecimal hourlyRate;
    private LocalDate hireDate;
    private LocalDate fireDate;
    private Boolean active;
}