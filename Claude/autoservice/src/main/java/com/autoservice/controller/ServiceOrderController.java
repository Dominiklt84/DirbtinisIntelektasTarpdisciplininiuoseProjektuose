package com.autoservice.controller;

import com.autoservice.entity.OrderStatus;
import com.autoservice.entity.ServiceOrder;
import com.autoservice.service.ServiceOrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class ServiceOrderController {

    private final ServiceOrderService serviceOrderService;

    public ServiceOrderController(ServiceOrderService serviceOrderService) {
        this.serviceOrderService = serviceOrderService;
    }

    @GetMapping
    public List<ServiceOrder> getAll(@RequestParam(required = false) OrderStatus status) {
        return status != null ? serviceOrderService.findByStatus(status) : serviceOrderService.findAll();
    }

    @GetMapping("/{id}")
    public ServiceOrder getById(@PathVariable Long id) {
        return serviceOrderService.findById(id);
    }

    // Body: { "vehicleId": 1, "employeeId": 2, "description": "Tepalu keitimas" }
    @PostMapping
    public ResponseEntity<ServiceOrder> create(@RequestBody Map<String, Object> body) {
        Long vehicleId = Long.valueOf(body.get("vehicleId").toString());
        Long employeeId = body.get("employeeId") != null ? Long.valueOf(body.get("employeeId").toString()) : null;
        String description = (String) body.get("description");
        return ResponseEntity.ok(serviceOrderService.create(vehicleId, employeeId, description));
    }

    @PatchMapping("/{id}/status")
    public ServiceOrder updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return serviceOrderService.updateStatus(id, status);
    }

    @PostMapping("/{id}/parts")
    public ServiceOrder addPart(@PathVariable Long id, @RequestParam Long partId, @RequestParam int quantity) {
        return serviceOrderService.addPart(id, partId, quantity);
    }

    @PostMapping("/{id}/services")
    public ServiceOrder addService(@PathVariable Long id, @RequestParam Long serviceTypeId) {
        return serviceOrderService.addService(id, serviceTypeId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
