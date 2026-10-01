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

    public List<Part> findAll(boolean onlyActive) {
        return onlyActive ? partRepository.findByActiveTrue() : partRepository.findAll();
    }

    /** Dalys, kurias reikia užsakyti (likutis <= minimalaus lygio). */
    public List<Part> findLowStock() {
        return partRepository.findLowStock();
    }

    public Part findById(Long id) {
        return partRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dalis nerasta, id=" + id));
    }

    public Part create(Part part) {
        part.setActive(true);
        return partRepository.save(part);
    }

    public Part update(Long id, Part data) {
        Part existing = findById(id);
        existing.setSku(data.getSku());
        existing.setName(data.getName());
        existing.setManufacturer(data.getManufacturer());
        existing.setUnit(data.getUnit());
        existing.setPrice(data.getPrice());
        existing.setMinStockLevel(data.getMinStockLevel());
        return partRepository.save(existing);
    }

    /** Sandėlio papildymas (priėmimas). */
    public Part addStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Priimamas kiekis turi būti didesnis už 0");
        }
        Part part = findById(id);
        part.setQuantityInStock(part.getQuantityInStock() + quantity);
        return partRepository.save(part);
    }

    /** Likučio nurašymas; naudojama pridedant dalį prie užsakymo. */
    public Part reduceStock(Part part, int quantity) {
        if (part.getQuantityInStock() < quantity) {
            throw new IllegalArgumentException(
                    "Nepakanka dalies '" + part.getName() + "' sandėlyje (yra "
                            + part.getQuantityInStock() + ", reikia " + quantity + ")");
        }
        part.setQuantityInStock(part.getQuantityInStock() - quantity);
        return partRepository.save(part);
    }

    /** Likučio grąžinimas, kai dalis pašalinama iš užsakymo. */
    public Part returnStock(Part part, int quantity) {
        part.setQuantityInStock(part.getQuantityInStock() + quantity);
        return partRepository.save(part);
    }

    public Part deactivate(Long id) {
        Part existing = findById(id);
        existing.setActive(false);
        return partRepository.save(existing);
    }
}
