package com.service.dto;

import com.service.enums.InvoiceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class InvoiceRequest {
    @NotNull private Long orderId;
    @NotNull private BigDecimal subtotal;
    @NotNull private BigDecimal vatAmount;
    @NotNull private BigDecimal total;
    private InvoiceStatus status;
    private LocalDate dueDate;
}