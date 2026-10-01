package com.service.dto;

import com.service.enums.AppointmentStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppointmentResponse {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long carId;
    private String carInfo;
    private Long mechanicId;
    private String mechanicName;
    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private AppointmentStatus status;
    private String notes;
}