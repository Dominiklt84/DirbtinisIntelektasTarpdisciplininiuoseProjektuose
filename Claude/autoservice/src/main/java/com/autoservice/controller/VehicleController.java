package com.autoservice.controller;

import com.autoservice.entity.Vehicle;
import com.autoservice.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<Vehicle> getAll(@RequestParam(defaultValue = "true") boolean onlyActive) {
        return vehicleService.findAll(onlyActive);
    }

    @GetMapping("/{id}")
    public Vehicle getById(@PathVariable Long id) {
        return vehicleService.findById(id);
    }

    @GetMapping("/by-client/{clientId}")
    public List<Vehicle> getByClient(@PathVariable Long clientId) {
        return vehicleService.findByClient(clientId);
    }

    @PostMapping("/client/{clientId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle create(@PathVariable Long clientId, @Valid @RequestBody Vehicle vehicle) {
        return vehicleService.create(clientId, vehicle);
    }

    @PutMapping("/{id}")
    public Vehicle update(@PathVariable Long id, @Valid @RequestBody Vehicle vehicle) {
        return vehicleService.update(id, vehicle);
    }

    @PatchMapping("/{id}/mileage")
    public Vehicle updateMileage(@PathVariable Long id, @RequestParam Integer mileageKm) {
        return vehicleService.updateMileage(id, mileageKm);
    }

    @PatchMapping("/{id}/deactivate")
    public Vehicle deactivate(@PathVariable Long id) {
        return vehicleService.deactivate(id);
    }
}
