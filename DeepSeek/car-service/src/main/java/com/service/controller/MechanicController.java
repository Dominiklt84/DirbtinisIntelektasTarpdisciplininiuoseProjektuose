package com.service.controller;

import com.service.dto.MechanicRequest;
import com.service.dto.MechanicResponse;
import com.service.service.MechanicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mechanics")
@RequiredArgsConstructor
public class MechanicController {
    private final MechanicService mechanicService;

    @GetMapping
    public List<MechanicResponse> getAll() {
        return mechanicService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MechanicResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(mechanicService.findById(id));
    }

    @PostMapping
    public ResponseEntity<MechanicResponse> create(@Valid @RequestBody MechanicRequest req) {
        return ResponseEntity.ok(mechanicService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MechanicResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody MechanicRequest req) {
        return ResponseEntity.ok(mechanicService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        mechanicService.delete(id);
        return ResponseEntity.noContent().build();
    }
}