package com.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReviewRequest {
    @NotNull private Long orderId;
    @NotNull private Long customerId;
    @NotNull @Min(1) @Max(5) private Integer rating;
    private String comment;
}