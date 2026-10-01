package com.autoservice.controller;

import com.autoservice.entity.ServiceType;
import com.autoservice.service.ServiceTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public List<ServiceType> getAll(@RequestParam(defaultValue = "true") boolean onlyActive) {
        return serviceTypeService.findAll(onlyActive);
    }

    @GetMapping("/{id}")
    public ServiceType getById(@PathVariable Long id) {
        return serviceTypeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceType create(@Valid @RequestBody ServiceType serviceType) {
        return serviceTypeService.create(serviceType);
    }

    @PutMapping("/{id}")
    public ServiceType update(@PathVariable Long id, @Valid @RequestBody ServiceType serviceType) {
        return serviceTypeService.update(id, serviceType);
    }

    @PatchMapping("/{id}/deactivate")
    public ServiceType deactivate(@PathVariable Long id) {
        return serviceTypeService.deactivate(id);
    }
}
