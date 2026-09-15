package com.autoservice.service;

import com.autoservice.entity.Appointment;
import com.autoservice.entity.AppointmentStatus;
import com.autoservice.entity.Client;
import com.autoservice.entity.Vehicle;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ClientService clientService;
    private final VehicleService vehicleService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                               ClientService clientService,
                               VehicleService vehicleService) {
        this.appointmentRepository = appointmentRepository;
        this.clientService = clientService;
        this.vehicleService = vehicleService;
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> findByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date);
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vizitas nerastas, id=" + id));
    }

    public Appointment create(Long clientId, Long vehicleId, Appointment data) {
        Client client = clientService.findById(clientId);
        data.setClient(client);
        if (vehicleId != null) {
            Vehicle vehicle = vehicleService.findById(vehicleId);
            data.setVehicle(vehicle);
        }
        data.setStatus(AppointmentStatus.SCHEDULED);
        return appointmentRepository.save(data);
    }

    public Appointment updateStatus(Long id, AppointmentStatus status) {
        Appointment appointment = findById(id);
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }

    public void delete(Long id) {
        Appointment existing = findById(id);
        appointmentRepository.delete(existing);
    }
}
