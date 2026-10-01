package com.autoservice.dto;

import com.autoservice.entity.Invoice;
import com.autoservice.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Sąskaitos atsakymas su apskaičiuota apmokėjimo būsena.
 * Būsena nesaugoma DB — gaunama iš mokėjimų sumos.
 */
public class InvoiceResponse {

    private Long id;
    private Long orderId;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private PaymentStatus paymentStatus;
    private LocalDate issuedDate;
    private List<PaymentDto> payments;

    public static InvoiceResponse from(Invoice invoice) {
        InvoiceResponse r = new InvoiceResponse();
        r.id = invoice.getId();
        r.orderId = invoice.getOrder().getId();
        r.amount = invoice.getAmount();
        r.paidAmount = invoice.getPaidAmount();
        r.remainingAmount = invoice.getRemainingAmount();
        r.paymentStatus = invoice.getPaymentStatus();
        r.issuedDate = invoice.getIssuedDate();
        r.payments = invoice.getPayments().stream().map(PaymentDto::from).toList();
        return r;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public LocalDate getIssuedDate() { return issuedDate; }
    public List<PaymentDto> getPayments() { return payments; }
}
