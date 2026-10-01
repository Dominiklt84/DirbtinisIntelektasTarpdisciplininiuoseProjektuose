package com.autoservice.controller;

import com.autoservice.entity.Part;
import com.autoservice.service.PartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public List<Part> getAll(@RequestParam(defaultValue = "true") boolean onlyActive) {
        return partService.findAll(onlyActive);
    }

    /** Dalys, kurių likutis pasiekęs minimalų lygį — reikia užsakyti. */
    @GetMapping("/low-stock")
    public List<Part> getLowStock() {
        return partService.findLowStock();
    }

    @GetMapping("/{id}")
    public Part getById(@PathVariable Long id) {
        return partService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Part create(@Valid @RequestBody Part part) {
        return partService.create(part);
    }

    @PutMapping("/{id}")
    public Part update(@PathVariable Long id, @Valid @RequestBody Part part) {
        return partService.update(id, part);
    }

    /** Sandėlio papildymas. */
    @PatchMapping("/{id}/stock")
    public Part addStock(@PathVariable Long id, @RequestParam int quantity) {
        return partService.addStock(id, quantity);
    }

    @PatchMapping("/{id}/deactivate")
    public Part deactivate(@PathVariable Long id) {
        return partService.deactivate(id);
    }
}
