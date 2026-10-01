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
        return appointmentRepository.findByAppointmentDateOrderByAppointmentTimeAsc(date);
    }

    public List<Appointment> findByDateRange(LocalDate from, LocalDate to) {
        return appointmentRepository.findByAppointmentDateBetween(from, to);
    }

    public List<Appointment> findByClient(Long clientId) {
        return appointmentRepository.findByClientId(clientId);
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vizitas nerastas, id=" + id));
    }

    public Appointment create(Long clientId, Long vehicleId, Appointment data) {
        Client client = clientService.findById(clientId);
        if (Boolean.FALSE.equals(client.getActive())) {
            throw new IllegalArgumentException("Negalima registruoti vizito deaktyvuotam klientui");
        }
        if (data.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Vizito data negali būti praeityje");
        }

        data.setClient(client);
        if (vehicleId != null) {
            Vehicle vehicle = vehicleService.findById(vehicleId);
            if (!vehicle.getClient().getId().equals(clientId)) {
                throw new IllegalArgumentException("Nurodytas automobilis nepriklauso šiam klientui");
            }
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

    public Appointment reschedule(Long id, Appointment data) {
        Appointment appointment = findById(id);
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("Užbaigto ar atšaukto vizito perkelti nebegalima");
        }
        appointment.setAppointmentDate(data.getAppointmentDate());
        appointment.setAppointmentTime(data.getAppointmentTime());
        appointment.setNotes(data.getNotes());
        return appointmentRepository.save(appointment);
    }

    public void delete(Long id) {
        Appointment existing = findById(id);
        appointmentRepository.delete(existing);
    }
}
