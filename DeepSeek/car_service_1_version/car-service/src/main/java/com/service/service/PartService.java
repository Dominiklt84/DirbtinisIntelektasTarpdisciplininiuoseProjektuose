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

    public PartResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Part getEntity(Long id) {
        return partRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dalis nerasta: " + id));
    }

    public PartResponse create(PartRequest req) {
        Part p = Part.builder()
                .name(req.getName())
                .partNumber(req.getPartNumber())
                .price(req.getPrice())
                .stockQuantity(req.getStockQuantity() != null ? req.getStockQuantity() : 0)
                .build();
        return toResponse(partRepository.save(p));
    }

    public PartResponse update(Long id, PartRequest req) {
        Part p = getEntity(id);
        p.setName(req.getName());
        p.setPartNumber(req.getPartNumber());
        p.setPrice(req.getPrice());
        if (req.getStockQuantity() != null) p.setStockQuantity(req.getStockQuantity());
        return toResponse(partRepository.save(p));
    }

    public void delete(Long id) {
        if (!partRepository.existsById(id)) {
            throw new ResourceNotFoundException("Dalis nerasta: " + id);
        }
        partRepository.deleteById(id);
    }

    private PartResponse toResponse(Part p) {
        return PartResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .partNumber(p.getPartNumber())
                .price(p.getPrice())
                .stockQuantity(p.getStockQuantity())
                .build();
    }
}