package com.autoservice.controller;

import com.autoservice.entity.Appointment;
import com.autoservice.entity.AppointmentStatus;
import com.autoservice.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<Appointment> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long clientId) {
        if (date != null) return appointmentService.findByDate(date);
        if (from != null && to != null) return appointmentService.findByDateRange(from, to);
        if (clientId != null) return appointmentService.findByClient(clientId);
        return appointmentService.findAll();
    }

    @GetMapping("/{id}")
    public Appointment getById(@PathVariable Long id) {
        return appointmentService.findById(id);
    }

    @PostMapping("/client/{clientId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment create(@PathVariable Long clientId,
                               @RequestParam(required = false) Long vehicleId,
                               @Valid @RequestBody Appointment appointment) {
        return appointmentService.create(clientId, vehicleId, appointment);
    }

    @PutMapping("/{id}")
    public Appointment reschedule(@PathVariable Long id, @Valid @RequestBody Appointment appointment) {
        return appointmentService.reschedule(id, appointment);
    }

    @PatchMapping("/{id}/status")
    public Appointment updateStatus(@PathVariable Long id, @RequestParam AppointmentStatus status) {
        return appointmentService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
