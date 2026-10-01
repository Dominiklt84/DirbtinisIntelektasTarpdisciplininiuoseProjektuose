package com.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SupplierRequest {
    @NotBlank private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String notes;
}