package com.service.service;

import com.service.dto.PartRequest;
import com.service.dto.PartResponse;
import com.service.entity.Part;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartService {

    private final PartRepository partRepository;

    public List<PartResponse> findAll() {
        return partRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<PartResponse> findLowStock() {
        return partRepository.findLowStockParts().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PartResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Part getEntity(Long id) {
        return partRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dalis nerasta: " + id));
    }

    public PartResponse create(PartRequest req) {
        Part p = Part.builder()
                .partNumber(req.getPartNumber())
                .name(req.getName())
                .description(req.getDescription())
                .manufacturer(req.getManufacturer())
                .category(req.getCategory())
                .purchasePrice(req.getPurchasePrice())
                .sellPrice(req.getSellPrice())
                .stockQuantity(req.getStockQuantity() != null ? req.getStockQuantity() : 0)
                .minStockLevel(req.getMinStockLevel() != null ? req.getMinStockLevel() : 0)
                .location(req.getLocation())
                .active(req.getActive() != null ? req.getActive() : true)
                .build();
        return toResponse(partRepository.save(p));
    }

    public PartResponse update(Long id, PartRequest req) {
        Part p = getEntity(id);
        p.setPartNumber(req.getPartNumber());
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setManufacturer(req.getManufacturer());
        p.setCategory(req.getCategory());
        p.setPurchasePrice(req.getPurchasePrice());
        p.setSellPrice(req.getSellPrice());
        if (req.getStockQuantity() != null) p.setStockQuantity(req.getStockQuantity());
        if (req.getMinStockLevel() != null) p.setMinStockLevel(req.getMinStockLevel());
        p.setLocation(req.getLocation());
        if (req.getActive() != null) p.setActive(req.getActive());
        return toResponse(partRepository.save(p));
    }

    public void delete(Long id) {
        Part p = getEntity(id);
        p.setActive(false);
        partRepository.save(p);
    }

    private PartResponse toResponse(Part p) {
        return PartResponse.builder()
                .id(p.getId())
                .partNumber(p.getPartNumber())
                .name(p.getName())
                .description(p.getDescription())
                .manufacturer(p.getManufacturer())
                .category(p.getCategory())
                .purchasePrice(p.getPurchasePrice())
                .sellPrice(p.getSellPrice())
                .stockQuantity(p.getStockQuantity())
                .minStockLevel(p.getMinStockLevel())
                .location(p.getLocation())
                .active(p.getActive())
                .build();
    }
}