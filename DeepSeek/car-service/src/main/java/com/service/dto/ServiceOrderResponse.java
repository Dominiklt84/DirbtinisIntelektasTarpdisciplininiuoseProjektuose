package com.service.dto;

import com.service.enums.OrderStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceOrderResponse {
    private Long id;
    private String orderNumber;
    private Long carId;
    private String carInfo;
    private OrderStatus status;
    private String description;
    private String diagnosis;
    private Integer mileageAtService;
    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private BigDecimal estimatedCost;
    private BigDecimal totalCost;
    private Boolean paid;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private List<OrderServiceResponse> orderServices;
    private List<OrderPartResponse> orderParts;
}