package com.autoservice.controller;

import com.autoservice.dto.InvoiceResponse;
import com.autoservice.dto.PaymentDto;
import com.autoservice.dto.PaymentRequest;
import com.autoservice.entity.PaymentMethod;
import com.autoservice.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public List<InvoiceResponse> getAll() {
        return invoiceService.findAll().stream().map(InvoiceResponse::from).toList();
    }

    @GetMapping("/{id}")
    public InvoiceResponse getById(@PathVariable Long id) {
        return InvoiceResponse.from(invoiceService.findById(id));
    }

    @GetMapping("/by-order/{orderId}")
    public InvoiceResponse getByOrder(@PathVariable Long orderId) {
        return InvoiceResponse.from(invoiceService.findByOrder(orderId));
    }

    @PostMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse createForOrder(@PathVariable Long orderId) {
        return InvoiceResponse.from(invoiceService.createForOrder(orderId));
    }

    /** Registruoja dalinį arba pilną mokėjimą. */
    @PostMapping("/{id}/payments")
    public InvoiceResponse registerPayment(@PathVariable Long id,
                                            @Valid @RequestBody PaymentRequest request) {
        return InvoiceResponse.from(
                invoiceService.registerPayment(id, request.getAmount(), request.getPaymentMethod()));
    }

    /** Apmoka visą likusią sumą vienu mokėjimu. */
    @PostMapping("/{id}/pay-in-full")
    public InvoiceResponse payInFull(@PathVariable Long id, @RequestParam PaymentMethod method) {
        return InvoiceResponse.from(invoiceService.payInFull(id, method));
    }

    @GetMapping("/{id}/payments")
    public List<PaymentDto> getPayments(@PathVariable Long id) {
        return invoiceService.findPayments(id).stream().map(PaymentDto::from).toList();
    }
}
