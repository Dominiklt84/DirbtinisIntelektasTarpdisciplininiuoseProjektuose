package com.service.service;

import com.service.dto.InvoiceRequest;
import com.service.dto.InvoiceResponse;
import com.service.entity.Customer;
import com.service.entity.Invoice;
import com.service.entity.ServiceOrder;
import com.service.enums.InvoiceStatus;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.CustomerRepository;
import com.service.repository.InvoiceRepository;
import com.service.repository.ServiceOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ServiceOrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public List<InvoiceResponse> findAll() {
        return invoiceRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public InvoiceResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Invoice getEntity(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sąskaita nerasta: " + id));
    }

    @Transactional
    public InvoiceResponse create(InvoiceRequest req) {
        ServiceOrder order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymas nerastas: " + req.getOrderId()));
        Customer customer = order.getCar().getCustomer();

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .order(order)
                .customer(customer)
                .status(req.getStatus() != null ? req.getStatus() : InvoiceStatus.DRAFT)
                .subtotal(req.getSubtotal())
                .vatAmount(req.getVatAmount())
                .total(req.getTotal())
                .dueDate(req.getDueDate())
                .build();

        if (invoice.getStatus() == InvoiceStatus.ISSUED) {
            invoice.setIssuedAt(LocalDateTime.now());
        }
        return toResponse(invoiceRepository.save(invoice));
    }

    @Transactional
    public InvoiceResponse markAsPaid(Long id) {
        Invoice invoice = getEntity(id);
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidAt(LocalDateTime.now());
        return toResponse(invoiceRepository.save(invoice));
    }

    @Transactional
    public InvoiceResponse issue(Long id) {
        Invoice invoice = getEntity(id);
        invoice.setStatus(InvoiceStatus.ISSUED);
        invoice.setIssuedAt(LocalDateTime.now());
        return toResponse(invoiceRepository.save(invoice));
    }

    private String generateInvoiceNumber() {
        int year = Year.now().getValue();
        long count = invoiceRepository.count() + 1;
        return String.format("INV-%d-%05d", year, count);
    }

    private InvoiceResponse toResponse(Invoice i) {
        return InvoiceResponse.builder()
                .id(i.getId())
                .invoiceNumber(i.getInvoiceNumber())
                .orderId(i.getOrder().getId())
                .orderNumber(i.getOrder().getOrderNumber())
                .customerId(i.getCustomer().getId())
                .customerName(i.getCustomer().getFirstName() + " " + i.getCustomer().getLastName())
                .status(i.getStatus())
                .subtotal(i.getSubtotal())
                .vatAmount(i.getVatAmount())
                .total(i.getTotal())
                .issuedAt(i.getIssuedAt())
                .dueDate(i.getDueDate())
                .paidAt(i.getPaidAt())
                .pdfPath(i.getPdfPath())
                .build();
    }
}