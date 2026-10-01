package com.service.repository;

import com.service.entity.Appointment;
import com.service.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCustomerId(Long customerId);
    List<Appointment> findByMechanicIdAndScheduledAtBetween(
            Long mechanicId, LocalDateTime from, LocalDateTime to);
    List<Appointment> findByStatus(AppointmentStatus status);
}