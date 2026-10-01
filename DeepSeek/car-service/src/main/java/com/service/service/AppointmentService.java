package com.service.service;

import com.service.dto.AppointmentRequest;
import com.service.dto.AppointmentResponse;
import com.service.entity.Appointment;
import com.service.entity.Car;
import com.service.entity.Customer;
import com.service.entity.Mechanic;
import com.service.enums.AppointmentStatus;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.AppointmentRepository;
import com.service.repository.CarRepository;
import com.service.repository.CustomerRepository;
import com.service.repository.MechanicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final CarRepository carRepository;
    private final MechanicRepository mechanicRepository;

    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public AppointmentResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Appointment getEntity(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervacija nerasta: " + id));
    }

    @Transactional
    public AppointmentResponse create(AppointmentRequest req) {
        Customer customer = customerRepository.findByIdAndDeletedAtIsNull(req.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas: " + req.getCustomerId()));
        Car car = carRepository.findByIdAndDeletedAtIsNull(req.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + req.getCarId()));
        Mechanic mechanic = null;
        if (req.getMechanicId() != null) {
            mechanic = mechanicRepository.findById(req.getMechanicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mechanikas nerastas: " + req.getMechanicId()));
        }

        Appointment a = Appointment.builder()
                .customer(customer)
                .car(car)
                .mechanic(mechanic)
                .scheduledAt(req.getScheduledAt())
                .durationMinutes(req.getDurationMinutes() != null ? req.getDurationMinutes() : 60)
                .status(req.getStatus() != null ? req.getStatus() : AppointmentStatus.PENDING)
                .notes(req.getNotes())
                .build();
        return toResponse(appointmentRepository.save(a));
    }

    @Transactional
    public AppointmentResponse update(Long id, AppointmentRequest req) {
        Appointment a = getEntity(id);
        if (req.getCustomerId() != null) {
            Customer customer = customerRepository.findByIdAndDeletedAtIsNull(req.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas: " + req.getCustomerId()));
            a.setCustomer(customer);
        }
        if (req.getCarId() != null) {
            Car car = carRepository.findByIdAndDeletedAtIsNull(req.getCarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + req.getCarId()));
            a.setCar(car);
        }
        if (req.getMechanicId() != null) {
            Mechanic mechanic = mechanicRepository.findById(req.getMechanicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mechanikas nerastas: " + req.getMechanicId()));
            a.setMechanic(mechanic);
        }
        a.setScheduledAt(req.getScheduledAt());
        if (req.getDurationMinutes() != null) a.setDurationMinutes(req.getDurationMinutes());
        if (req.getStatus() != null) a.setStatus(req.getStatus());
        a.setNotes(req.getNotes());
        return toResponse(appointmentRepository.save(a));
    }

    public void delete(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rezervacija nerasta: " + id);
        }
        appointmentRepository.deleteById(id);
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .customerId(a.getCustomer().getId())
                .customerName(a.getCustomer().getFirstName() + " " + a.getCustomer().getLastName())
                .carId(a.getCar().getId())
                .carInfo(a.getCar().getMake() + " " + a.getCar().getModel()
                        + " (" + a.getCar().getLicensePlate() + ")")
                .mechanicId(a.getMechanic() != null ? a.getMechanic().getId() : null)
                .mechanicName(a.getMechanic() != null
                        ? a.getMechanic().getFirstName() + " " + a.getMechanic().getLastName()
                        : null)
                .scheduledAt(a.getScheduledAt())
                .durationMinutes(a.getDurationMinutes())
                .status(a.getStatus())
                .notes(a.getNotes())
                .build();
    }
}