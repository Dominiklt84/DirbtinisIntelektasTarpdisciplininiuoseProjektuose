package com.autoservice.dto;

import com.autoservice.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/** Mokėjimo registravimo užklausa. */
public class PaymentRequest {

    @NotNull(message = "Suma privaloma")
    @Positive(message = "Suma turi būti didesnė už 0")
    private BigDecimal amount;

    @NotNull(message = "Mokėjimo būdas privalomas")
    private PaymentMethod paymentMethod;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
}
