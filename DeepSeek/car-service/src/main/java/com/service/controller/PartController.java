package com.service.controller;

import com.service.dto.PartRequest;
import com.service.dto.PartResponse;
import com.service.service.PartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {
    private final PartService partService;

    @GetMapping
    public List<PartResponse> getAll() {
        return partService.findAll();
    }

    @GetMapping("/low-stock")
    public List<PartResponse> getLowStock() {
        return partService.findLowStock();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PartResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(partService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PartResponse> create(@Valid @RequestBody PartRequest req) {
        return ResponseEntity.ok(partService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PartResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody PartRequest req) {
        return ResponseEntity.ok(partService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        partService.delete(id);
        return ResponseEntity.noContent().build();
    }
}