package com.autoservice.controller;

import com.autoservice.entity.Invoice;
import com.autoservice.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public List<Invoice> getAll() {
        return invoiceService.findAll();
    }

    @GetMapping("/{id}")
    public Invoice getById(@PathVariable Long id) {
        return invoiceService.findById(id);
    }

    @PostMapping("/order/{orderId}")
    public ResponseEntity<Invoice> createForOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(invoiceService.createForOrder(orderId));
    }

    @PatchMapping("/{id}/pay")
    public Invoice markPaid(@PathVariable Long id) {
        return invoiceService.markPaid(id);
    }
}
