package com.service.controller;

import com.service.dto.ServiceRequest;
import com.service.dto.ServiceResponse;
import com.service.service.ServiceCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceCatalogController {
    private final ServiceCatalogService serviceCatalog;

    @GetMapping
    public List<ServiceResponse> getAll() {
        return serviceCatalog.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceCatalog.findById(id));
    }

    @PostMapping
    public ResponseEntity<ServiceResponse> create(@Valid @RequestBody ServiceRequest req) {
        return ResponseEntity.ok(serviceCatalog.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ServiceRequest req) {
        return ResponseEntity.ok(serviceCatalog.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceCatalog.delete(id);
        return ResponseEntity.noContent().build();
    }
}