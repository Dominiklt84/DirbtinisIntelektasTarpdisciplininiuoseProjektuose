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

    public List<Vehicle> findAll(boolean onlyActive) {
        return onlyActive ? vehicleRepository.findByActiveTrue() : vehicleRepository.findAll();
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
        if (Boolean.FALSE.equals(client.getActive())) {
            throw new IllegalArgumentException("Negalima registruoti automobilio deaktyvuotam klientui");
        }
        vehicle.setClient(client);
        vehicle.setActive(true);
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
        if (data.getMileageKm() != null) {
            updateMileageInternal(existing, data.getMileageKm());
        }
        return vehicleRepository.save(existing);
    }

    /** Ridą leidžiama tik didinti — apsauga nuo klaidingo įvedimo. */
    public Vehicle updateMileage(Long id, Integer mileageKm) {
        Vehicle vehicle = findById(id);
        updateMileageInternal(vehicle, mileageKm);
        return vehicleRepository.save(vehicle);
    }

    private void updateMileageInternal(Vehicle vehicle, Integer newMileage) {
        if (newMileage == null || newMileage < 0) {
            throw new IllegalArgumentException("Rida negali būti neigiama");
        }
        if (vehicle.getMileageKm() != null && newMileage < vehicle.getMileageKm()) {
            throw new IllegalArgumentException(
                    "Nauja rida (" + newMileage + " km) mažesnė už esamą (" + vehicle.getMileageKm() + " km)");
        }
        vehicle.setMileageKm(newMileage);
    }

    public Vehicle deactivate(Long id) {
        Vehicle existing = findById(id);
        existing.setActive(false);
        return vehicleRepository.save(existing);
    }
}
