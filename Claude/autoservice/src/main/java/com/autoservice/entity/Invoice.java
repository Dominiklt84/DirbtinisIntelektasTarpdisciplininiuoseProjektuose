package com.autoservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoice")
public class Invoice extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private ServiceOrder order;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "issued_date", nullable = false)
    private LocalDate issuedDate = LocalDate.now();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    public Invoice() {}

    /** Kiek iš viso sumokėta pagal šią sąskaitą. */
    @Transient
    public BigDecimal getPaidAmount() {
        return payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Kiek dar liko sumokėti (niekada neneigiama). */
    @Transient
    public BigDecimal getRemainingAmount() {
        BigDecimal remaining = amount.subtract(getPaidAmount());
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    /** Būsena skaičiuojama iš mokėjimų, o ne saugoma DB atskirai. */
    @Transient
    public PaymentStatus getPaymentStatus() {
        BigDecimal paid = getPaidAmount();
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            return PaymentStatus.UNPAID;
        }
        return paid.compareTo(amount) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIALLY_PAID;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ServiceOrder getOrder() { return order; }
    public void setOrder(ServiceOrder order) { this.order = order; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getIssuedDate() { return issuedDate; }
    public void setIssuedDate(LocalDate issuedDate) { this.issuedDate = issuedDate; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
}
