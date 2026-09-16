package com.service.controller;

import com.service.dto.CarRequest;
import com.service.dto.CarResponse;
import com.service.service.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {
    private final CarService carService;

    @GetMapping
    public List<CarResponse> getAll() {
        return carService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(carService.findById(id));
    }

    @GetMapping("/by-customer/{customerId}")
    public List<CarResponse> getByCustomer(@PathVariable Long customerId) {
        return carService.findByCustomer(customerId);
    }

    @PostMapping
    public ResponseEntity<CarResponse> create(@Valid @RequestBody CarRequest req) {
        return ResponseEntity.ok(carService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarResponse> update(@PathVariable Long id,
                                              @Valid @RequestBody CarRequest req) {
        return ResponseEntity.ok(carService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        carService.delete(id);
        return ResponseEntity.noContent().build();
    }
}