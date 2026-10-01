package com.service.service;

import com.service.dto.CustomerRequest;
import com.service.dto.CustomerResponse;
import com.service.entity.Customer;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerResponse> findAll() {
        return customerRepository.findAllByDeletedAtIsNull().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public CustomerResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Customer getEntity(Long id) {
        return customerRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas: " + id));
    }

    public CustomerResponse create(CustomerRequest req) {
        Customer c = Customer.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .companyName(req.getCompanyName())
                .vatCode(req.getVatCode())
                .addressLine(req.getAddressLine())
                .city(req.getCity())
                .postalCode(req.getPostalCode())
                .country(req.getCountry() != null ? req.getCountry() : "Lietuva")
                .notes(req.getNotes())
                .build();
        return toResponse(customerRepository.save(c));
    }

    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer c = getEntity(id);
        c.setFirstName(req.getFirstName());
        c.setLastName(req.getLastName());
        c.setEmail(req.getEmail());
        c.setPhone(req.getPhone());
        c.setCompanyName(req.getCompanyName());
        c.setVatCode(req.getVatCode());
        c.setAddressLine(req.getAddressLine());
        c.setCity(req.getCity());
        c.setPostalCode(req.getPostalCode());
        c.setCountry(req.getCountry());
        c.setNotes(req.getNotes());
        return toResponse(customerRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Customer c = getEntity(id);
        c.setDeletedAt(LocalDateTime.now());
        customerRepository.save(c);
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .companyName(c.getCompanyName())
                .vatCode(c.getVatCode())
                .addressLine(c.getAddressLine())
                .city(c.getCity())
                .postalCode(c.getPostalCode())
                .country(c.getCountry())
                .notes(c.getNotes())
                .createdAt(c.getCreatedAt())
                .build();
    }
}