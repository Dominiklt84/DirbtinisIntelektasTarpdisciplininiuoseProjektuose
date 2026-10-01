package com.service.dto;

import com.service.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ServiceOrderRequest {
    @NotNull private Long carId;
    private OrderStatus status;
    private String description;
    private String diagnosis;
    private Integer mileageAtService;
    private LocalDateTime scheduledAt;
    private BigDecimal estimatedCost;
}