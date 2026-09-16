package com.service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceOrderResponse {
    private Long id;
    private Long carId;
    private String carInfo;
    private String status;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private BigDecimal totalCost;
    private List<OrderServiceResponse> orderServices;
    private List<OrderPartResponse> orderParts;
}