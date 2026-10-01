package com.service.dto;

import com.service.enums.InvoiceStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InvoiceResponse {
    private Long id;
    private String invoiceNumber;
    private Long orderId;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private InvoiceStatus status;
    private BigDecimal subtotal;
    private BigDecimal vatAmount;
    private BigDecimal total;
    private LocalDateTime issuedAt;
    private LocalDate dueDate;
    private LocalDateTime paidAt;
    private String pdfPath;
}