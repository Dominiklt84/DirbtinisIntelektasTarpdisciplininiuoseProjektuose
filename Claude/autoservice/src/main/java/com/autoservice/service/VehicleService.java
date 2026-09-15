package com.autoservice.service;

import com.autoservice.entity.Client;
import com.autoservice.entity.Vehicle;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final ClientService clientService;

    public VehicleService(VehicleRepository vehicleRepository, ClientService clientService) {
        this.vehicleRepository = vehicleRepository;
        this.clientService = clientService;
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    public List<Vehicle> findByClient(Long clientId) {
        return vehicleRepository.findByClientId(clientId);
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas, id=" + id));
    }

    public Vehicle create(Long clientId, Vehicle vehicle) {
        Client client = clientService.findById(clientId);
        vehicle.setClient(client);
        return vehicleRepository.save(vehicle);
    }

    public Vehicle update(Long id, Vehicle data) {
        Vehicle existing = findById(id);
        existing.setMake(data.getMake());
        existing.setModel(data.getModel());
        existing.setManufactureYear(data.getManufactureYear());
        existing.setVin(data.getVin());
        existing.setLicensePlate(data.getLicensePlate());
        existing.setColor(data.getColor());
        return vehicleRepository.save(existing);
    }

    public void delete(Long id) {
        Vehicle existing = findById(id);
        vehicleRepository.delete(existing);
    }
}
