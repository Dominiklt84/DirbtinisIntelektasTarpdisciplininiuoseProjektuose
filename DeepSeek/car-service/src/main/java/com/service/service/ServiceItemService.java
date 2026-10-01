package com.service.service;

import com.service.dto.ServiceItemRequest;
import com.service.dto.ServiceItemResponse;
import com.service.entity.ServiceItem;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.ServiceItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    public List<ServiceItemResponse> findAll() {
        return serviceItemRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ServiceItemResponse> findActive() {
        return serviceItemRepository.findByActiveTrue().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ServiceItemResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public ServiceItem getEntity(Long id) {
        return serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paslauga nerasta: " + id));
    }

    public ServiceItemResponse create(ServiceItemRequest req) {
        ServiceItem s = ServiceItem.builder()
                .code(req.getCode())
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .estimatedHours(req.getEstimatedHours())
                .category(req.getCategory())
                .active(req.getActive() != null ? req.getActive() : true)
                .build();
        return toResponse(serviceItemRepository.save(s));
    }

    public ServiceItemResponse update(Long id, ServiceItemRequest req) {
        ServiceItem s = getEntity(id);
        s.setCode(req.getCode());
        s.setName(req.getName());
        s.setDescription(req.getDescription());
        s.setPrice(req.getPrice());
        s.setEstimatedHours(req.getEstimatedHours());
        s.setCategory(req.getCategory());
        if (req.getActive() != null) s.setActive(req.getActive());
        return toResponse(serviceItemRepository.save(s));
    }

    public void delete(Long id) {
        ServiceItem s = getEntity(id);
        s.setActive(false);
        serviceItemRepository.save(s);
    }

    private ServiceItemResponse toResponse(ServiceItem s) {
        return ServiceItemResponse.builder()
                .id(s.getId())
                .code(s.getCode())
                .name(s.getName())
                .description(s.getDescription())
                .price(s.getPrice())
                .estimatedHours(s.getEstimatedHours())
                .category(s.getCategory())
                .active(s.getActive())
                .build();
    }
}