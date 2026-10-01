package com.service.dto;

import com.service.enums.UserRole;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private Boolean active;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
}