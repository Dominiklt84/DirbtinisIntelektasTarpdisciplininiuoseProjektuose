package com.service.service;

import com.service.dto.ServiceRequest;
import com.service.dto.ServiceResponse;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceCatalogService {

    private final ServiceRepository serviceRepository;

    public List<ServiceResponse> findAll() {
        return serviceRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ServiceResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public com.service.entity.Service getEntity(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paslauga nerasta: " + id));
    }

    public ServiceResponse create(ServiceRequest req) {
        com.service.entity.Service s = com.service.entity.Service.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .estimatedHours(req.getEstimatedHours())
                .build();
        return toResponse(serviceRepository.save(s));
    }

    public ServiceResponse update(Long id, ServiceRequest req) {
        com.service.entity.Service s = getEntity(id);
        s.setName(req.getName());
        s.setDescription(req.getDescription());
        s.setPrice(req.getPrice());
        s.setEstimatedHours(req.getEstimatedHours());
        return toResponse(serviceRepository.save(s));
    }

    public void delete(Long id) {
        if (!serviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paslauga nerasta: " + id);
        }
        serviceRepository.deleteById(id);
    }

    private ServiceResponse toResponse(com.service.entity.Service s) {
        return ServiceResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .price(s.getPrice())
                .estimatedHours(s.getEstimatedHours())
                .build();
    }
}