package com.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CustomerRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @Email private String email;
    @NotBlank private String phone;
    private String companyName;
    private String vatCode;
    private String addressLine;
    private String city;
    private String postalCode;
    private String country;
    private String notes;
}