package com.autoservice.service;

import com.autoservice.entity.Part;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.PartRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PartService {

    private final PartRepository partRepository;

    public PartService(PartRepository partRepository) {
        this.partRepository = partRepository;
    }

    public List<Part> findAll() {
        return partRepository.findAll();
    }

    public Part findById(Long id) {
        return partRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dalis nerasta, id=" + id));
    }

    public Part create(Part part) {
        return partRepository.save(part);
    }

    public Part update(Long id, Part data) {
        Part existing = findById(id);
        existing.setName(data.getName());
        existing.setManufacturer(data.getManufacturer());
        existing.setPrice(data.getPrice());
        existing.setQuantityInStock(data.getQuantityInStock());
        return partRepository.save(existing);
    }

    public void delete(Long id) {
        Part existing = findById(id);
        partRepository.delete(existing);
    }
}
