package com.autoservice.controller;

import com.autoservice.entity.Part;
import com.autoservice.service.PartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/parts")
public class PartController {

    private final PartService partService;

    public PartController(PartService partService) {
        this.partService = partService;
    }

    @GetMapping
    public List<Part> getAll() {
        return partService.findAll();
    }

    @GetMapping("/{id}")
    public Part getById(@PathVariable Long id) {
        return partService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Part> create(@Valid @RequestBody Part part) {
        return ResponseEntity.ok(partService.create(part));
    }

    @PutMapping("/{id}")
    public Part update(@PathVariable Long id, @Valid @RequestBody Part part) {
        return partService.update(id, part);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        partService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
