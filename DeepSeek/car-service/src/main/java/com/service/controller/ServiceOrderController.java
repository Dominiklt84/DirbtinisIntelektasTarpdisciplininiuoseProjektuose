package com.service.controller;

import com.service.dto.*;
import com.service.service.ServiceOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class ServiceOrderController {
    private final ServiceOrderService orderService;

    @GetMapping
    public List<ServiceOrderResponse> getAll() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceOrderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ServiceOrderResponse> create(@Valid @RequestBody ServiceOrderRequest req) {
        return ResponseEntity.ok(orderService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceOrderResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody ServiceOrderRequest req) {
        return ResponseEntity.ok(orderService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/services")
    public ResponseEntity<ServiceOrderResponse> addService(@PathVariable Long id,
                                                           @Valid @RequestBody OrderServiceRequest req) {
        return ResponseEntity.ok(orderService.addServiceToOrder(id, req));
    }

    @PostMapping("/{id}/parts")
    public ResponseEntity<ServiceOrderResponse> addPart(@PathVariable Long id,
                                                        @Valid @RequestBody OrderPartRequest req) {
        return ResponseEntity.ok(orderService.addPartToOrder(id, req));
    }

    @DeleteMapping("/{id}/services/{orderServiceId}")
    public ResponseEntity<ServiceOrderResponse> removeService(@PathVariable Long id,
                                                              @PathVariable Long orderServiceId) {
        orderService.removeServiceFromOrder(id, orderServiceId);
        return ResponseEntity.ok(orderService.findById(id));
    }

    @DeleteMapping("/{id}/parts/{orderPartId}")
    public ResponseEntity<ServiceOrderResponse> removePart(@PathVariable Long id,
                                                           @PathVariable Long orderPartId) {
        orderService.removePartFromOrder(id, orderPartId);
        return ResponseEntity.ok(orderService.findById(id));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<ServiceOrderResponse> markAsPaid(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.markAsPaid(id));
    }
}