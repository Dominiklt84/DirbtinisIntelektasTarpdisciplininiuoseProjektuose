package com.autoservice.service;

import com.autoservice.entity.ServiceType;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.ServiceTypeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;

    public ServiceTypeService(ServiceTypeRepository serviceTypeRepository) {
        this.serviceTypeRepository = serviceTypeRepository;
    }

    public List<ServiceType> findAll(boolean onlyActive) {
        return onlyActive ? serviceTypeRepository.findByActiveTrue() : serviceTypeRepository.findAll();
    }

    public ServiceType findById(Long id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paslaugos tipas nerastas, id=" + id));
    }

    public ServiceType create(ServiceType serviceType) {
        serviceType.setActive(true);
        return serviceTypeRepository.save(serviceType);
    }

    public ServiceType update(Long id, ServiceType data) {
        ServiceType existing = findById(id);
        existing.setName(data.getName());
        existing.setDescription(data.getDescription());
        existing.setBasePrice(data.getBasePrice());
        existing.setEstimatedDurationMinutes(data.getEstimatedDurationMinutes());
        return serviceTypeRepository.save(existing);
    }

    public ServiceType deactivate(Long id) {
        ServiceType existing = findById(id);
        existing.setActive(false);
        return serviceTypeRepository.save(existing);
    }
}
