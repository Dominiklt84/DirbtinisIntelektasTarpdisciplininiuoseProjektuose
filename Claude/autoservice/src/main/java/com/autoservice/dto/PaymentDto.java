package com.autoservice.dto;

import com.autoservice.entity.Payment;
import com.autoservice.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDto {

    private Long id;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private LocalDateTime paidAt;

    public static PaymentDto from(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.id = payment.getId();
        dto.amount = payment.getAmount();
        dto.paymentMethod = payment.getPaymentMethod();
        dto.paidAt = payment.getPaidAt();
        return dto;
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
