package com.service.service;

import com.service.dto.SupplierRequest;
import com.service.dto.SupplierResponse;
import com.service.entity.Supplier;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public List<SupplierResponse> findAll() {
        return supplierRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SupplierResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Supplier getEntity(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tiekėjas nerastas: " + id));
    }

    public SupplierResponse create(SupplierRequest req) {
        Supplier s = Supplier.builder()
                .name(req.getName())
                .contactPerson(req.getContactPerson())
                .phone(req.getPhone())
                .email(req.getEmail())
                .address(req.getAddress())
                .notes(req.getNotes())
                .build();
        return toResponse(supplierRepository.save(s));
    }

    public SupplierResponse update(Long id, SupplierRequest req) {
        Supplier s = getEntity(id);
        s.setName(req.getName());
        s.setContactPerson(req.getContactPerson());
        s.setPhone(req.getPhone());
        s.setEmail(req.getEmail());
        s.setAddress(req.getAddress());
        s.setNotes(req.getNotes());
        return toResponse(supplierRepository.save(s));
    }

    public void delete(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tiekėjas nerastas: " + id);
        }
        supplierRepository.deleteById(id);
    }

    private SupplierResponse toResponse(Supplier s) {
        return SupplierResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .contactPerson(s.getContactPerson())
                .phone(s.getPhone())
                .email(s.getEmail())
                .address(s.getAddress())
                .notes(s.getNotes())
                .createdAt(s.getCreatedAt())
                .build();
    }
}