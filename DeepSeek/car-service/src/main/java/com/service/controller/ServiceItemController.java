package com.service.controller;

import com.service.dto.ServiceItemRequest;
import com.service.dto.ServiceItemResponse;
import com.service.service.ServiceItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceItemController {
    private final ServiceItemService serviceItemService;

    @GetMapping
    public List<ServiceItemResponse> getAll() {
        return serviceItemService.findAll();
    }

    @GetMapping("/active")
    public List<ServiceItemResponse> getActive() {
        return serviceItemService.findActive();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceItemResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceItemService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ServiceItemResponse> create(@Valid @RequestBody ServiceItemRequest req) {
        return ResponseEntity.ok(serviceItemService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceItemResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody ServiceItemRequest req) {
        return ResponseEntity.ok(serviceItemService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}