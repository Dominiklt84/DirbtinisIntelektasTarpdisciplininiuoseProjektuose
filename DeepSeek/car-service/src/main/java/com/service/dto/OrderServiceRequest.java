package com.service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderServiceRequest {
    @NotNull private Long serviceId;
    private Long mechanicId;
    private BigDecimal hoursSpent;
    private String notes;
}