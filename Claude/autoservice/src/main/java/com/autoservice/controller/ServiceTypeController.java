package com.autoservice.controller;

import com.autoservice.entity.ServiceType;
import com.autoservice.service.ServiceTypeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/service-types")
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    public ServiceTypeController(ServiceTypeService serviceTypeService) {
        this.serviceTypeService = serviceTypeService;
    }

    @GetMapping
    public List<ServiceType> getAll() {
        return serviceTypeService.findAll();
    }

    @GetMapping("/{id}")
    public ServiceType getById(@PathVariable Long id) {
        return serviceTypeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ServiceType> create(@Valid @RequestBody ServiceType serviceType) {
        return ResponseEntity.ok(serviceTypeService.create(serviceType));
    }

    @PutMapping("/{id}")
    public ServiceType update(@PathVariable Long id, @Valid @RequestBody ServiceType serviceType) {
        return serviceTypeService.update(id, serviceType);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
