package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MechanicRequest {
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    private String specialization;
    private String phone;
    private LocalDate hireDate;
    private Boolean active;
}