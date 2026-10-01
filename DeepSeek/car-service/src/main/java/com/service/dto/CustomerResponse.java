package com.service.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String companyName;
    private String vatCode;
    private String addressLine;
    private String city;
    private String postalCode;
    private String country;
    private String notes;
    private LocalDateTime createdAt;
}