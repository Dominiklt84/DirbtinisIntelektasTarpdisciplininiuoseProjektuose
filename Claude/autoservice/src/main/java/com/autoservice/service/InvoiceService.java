package com.autoservice.service;

import com.autoservice.entity.*;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.InvoiceRepository;
import com.autoservice.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final ServiceOrderService serviceOrderService;

    public InvoiceService(InvoiceRepository invoiceRepository,
                           PaymentRepository paymentRepository,
                           ServiceOrderService serviceOrderService) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.serviceOrderService = serviceOrderService;
    }

    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sąskaita nerasta, id=" + id));
    }

    public Invoice findByOrder(Long orderId) {
        return invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymas neturi sąskaitos, orderId=" + orderId));
    }

    /** Išrašo sąskaitą užbaigtam užsakymui pagal jo galutinę kainą. */
    @Transactional
    public Invoice createForOrder(Long orderId) {
        ServiceOrder order = serviceOrderService.findById(orderId);

        if (invoiceRepository.existsByOrderId(orderId)) {
            throw new IllegalArgumentException("Šiam užsakymui sąskaita jau išrašyta");
        }
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new IllegalArgumentException("Sąskaitą galima išrašyti tik užbaigtam užsakymui");
        }

        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setAmount(order.getTotalPrice());
        invoice.setIssuedDate(LocalDate.now());
        return invoiceRepository.save(invoice);
    }

    /**
     * Registruoja mokėjimą. Sąskaita gali būti apmokėta dalimis ir
     * skirtingais būdais — būsena skaičiuojama iš mokėjimų sumos.
     */
    @Transactional
    public Invoice registerPayment(Long invoiceId, BigDecimal amount, PaymentMethod method) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Mokėjimo suma turi būti didesnė už 0");
        }
        Invoice invoice = findById(invoiceId);

        BigDecimal remaining = invoice.getRemainingAmount();
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Sąskaita jau pilnai apmokėta");
        }
        if (amount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException(
                    "Mokėjimo suma viršija likutį (" + remaining + ")");
        }

        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        paymentRepository.save(payment);

        invoice.getPayments().add(payment);
        return invoice;
    }

    /** Patogumo metodas: apmoka visą likutį vienu mokėjimu. */
    @Transactional
    public Invoice payInFull(Long invoiceId, PaymentMethod method) {
        Invoice invoice = findById(invoiceId);
        return registerPayment(invoiceId, invoice.getRemainingAmount(), method);
    }

    public List<Payment> findPayments(Long invoiceId) {
        findById(invoiceId);
        return paymentRepository.findByInvoiceId(invoiceId);
    }
}
