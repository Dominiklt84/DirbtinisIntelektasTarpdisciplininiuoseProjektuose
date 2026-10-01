package com.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderServiceResponse {
    private Long id;
    private Long serviceId;
    private String serviceName;
    private Long mechanicId;
    private String mechanicName;
    private BigDecimal hoursSpent;
    private BigDecimal price;
    private String notes;
}