package com.autoservice.repository;

import com.autoservice.entity.Appointment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Override
    @EntityGraph(attributePaths = {"client", "vehicle"})
    List<Appointment> findAll();

    @Override
    @EntityGraph(attributePaths = {"client", "vehicle"})
    Optional<Appointment> findById(Long id);

    @EntityGraph(attributePaths = {"client", "vehicle"})
    List<Appointment> findByAppointmentDateOrderByAppointmentTimeAsc(LocalDate date);

    @EntityGraph(attributePaths = {"client", "vehicle"})
    List<Appointment> findByClientId(Long clientId);

    @EntityGraph(attributePaths = {"client", "vehicle"})
    List<Appointment> findByAppointmentDateBetween(LocalDate from, LocalDate to);
}
