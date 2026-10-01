package com.autoservice.controller;

import com.autoservice.dto.CreateOrderRequest;
import com.autoservice.entity.OrderStatus;
import com.autoservice.entity.OrderStatusHistory;
import com.autoservice.entity.ServiceOrder;
import com.autoservice.service.ServiceOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class ServiceOrderController {

    private final ServiceOrderService serviceOrderService;

    public ServiceOrderController(ServiceOrderService serviceOrderService) {
        this.serviceOrderService = serviceOrderService;
    }

    @GetMapping
    public List<ServiceOrder> getAll(@RequestParam(required = false) OrderStatus status,
                                      @RequestParam(required = false) Long vehicleId,
                                      @RequestParam(required = false) Long clientId) {
        if (status != null) return serviceOrderService.findByStatus(status);
        if (vehicleId != null) return serviceOrderService.findByVehicle(vehicleId);
        if (clientId != null) return serviceOrderService.findByClient(clientId);
        return serviceOrderService.findAll();
    }

    @GetMapping("/{id}")
    public ServiceOrder getById(@PathVariable Long id) {
        return serviceOrderService.findById(id);
    }

    /** Užsakymo būsenos keitimo istorija (auditas). */
    @GetMapping("/{id}/history")
    public List<OrderStatusHistory> getHistory(@PathVariable Long id) {
        return serviceOrderService.findStatusHistory(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceOrder create(@Valid @RequestBody CreateOrderRequest request) {
        return serviceOrderService.create(
                request.getVehicleId(),
                request.getEmployeeId(),
                request.getDescription(),
                request.getMileageAtService());
    }

    @PatchMapping("/{id}/status")
    public ServiceOrder updateStatus(@PathVariable Long id,
                                      @RequestParam OrderStatus status,
                                      @RequestParam(required = false) Long changedBy) {
        return serviceOrderService.updateStatus(id, status, changedBy);
    }

    @PatchMapping("/{id}/employee")
    public ServiceOrder assignEmployee(@PathVariable Long id, @RequestParam Long employeeId) {
        return serviceOrderService.assignEmployee(id, employeeId);
    }

    @PostMapping("/{id}/parts")
    public ServiceOrder addPart(@PathVariable Long id,
                                 @RequestParam Long partId,
                                 @RequestParam int quantity) {
        return serviceOrderService.addPart(id, partId, quantity);
    }

    @DeleteMapping("/{id}/parts/{orderPartId}")
    public ServiceOrder removePart(@PathVariable Long id, @PathVariable Long orderPartId) {
        return serviceOrderService.removePart(id, orderPartId);
    }

    @PostMapping("/{id}/services")
    public ServiceOrder addService(@PathVariable Long id,
                                    @RequestParam Long serviceTypeId,
                                    @RequestParam(required = false) BigDecimal price) {
        return serviceOrderService.addService(id, serviceTypeId, price);
    }

    @DeleteMapping("/{id}/services/{orderServiceId}")
    public ServiceOrder removeService(@PathVariable Long id, @PathVariable Long orderServiceId) {
        return serviceOrderService.removeService(id, orderServiceId);
    }

    @PatchMapping("/{id}/discount")
    public ServiceOrder applyDiscount(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return serviceOrderService.applyDiscount(id, amount);
    }
}
