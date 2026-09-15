package com.autoservice.controller;

import com.autoservice.entity.Vehicle;
import com.autoservice.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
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
    public List<Vehicle> getAll() {
        return vehicleService.findAll();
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
    public ResponseEntity<Vehicle> create(@PathVariable Long clientId, @Valid @RequestBody Vehicle vehicle) {
        return ResponseEntity.ok(vehicleService.create(clientId, vehicle));
    }

    @PutMapping("/{id}")
    public Vehicle update(@PathVariable Long id, @Valid @RequestBody Vehicle vehicle) {
        return vehicleService.update(id, vehicle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
