package com.service.dto;

import com.service.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserRequest {
    @NotBlank private String username;
    private String password;       // tik kuriant / keičiant
    @Email @NotBlank private String email;
    @NotNull private UserRole role;
    private Boolean active;
}