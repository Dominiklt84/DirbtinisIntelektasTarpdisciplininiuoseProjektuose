package com.autoservice.service;

import com.autoservice.entity.Invoice;
import com.autoservice.entity.ServiceOrder;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ServiceOrderService serviceOrderService;

    public InvoiceService(InvoiceRepository invoiceRepository, ServiceOrderService serviceOrderService) {
        this.invoiceRepository = invoiceRepository;
        this.serviceOrderService = serviceOrderService;
    }

    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saskaita nerasta, id=" + id));
    }

    /** Israso saskaita pagal uzsakymo esama bendra kaina. */
    public Invoice createForOrder(Long orderId) {
        ServiceOrder order = serviceOrderService.findById(orderId);
        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setAmount(order.getTotalPrice());
        invoice.setIssuedDate(LocalDate.now());
        invoice.setPaid(false);
        return invoiceRepository.save(invoice);
    }

    public Invoice markPaid(Long invoiceId) {
        Invoice invoice = findById(invoiceId);
        invoice.setPaid(true);
        invoice.setPaidDate(LocalDate.now());
        return invoiceRepository.save(invoice);
    }
}
