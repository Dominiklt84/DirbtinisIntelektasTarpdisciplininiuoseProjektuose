package com.service.dto;

import com.service.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AppointmentRequest {
    @NotNull private Long customerId;
    @NotNull private Long carId;
    private Long mechanicId;
    @NotNull private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private AppointmentStatus status;
    private String notes;
}