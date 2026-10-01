package com.service.service;

import com.service.dto.MechanicRequest;
import com.service.dto.MechanicResponse;
import com.service.entity.Mechanic;
import com.service.entity.User;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.MechanicRepository;
import com.service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MechanicService {

    private final MechanicRepository mechanicRepository;
    private final UserRepository userRepository;

    public List<MechanicResponse> findAll() {
        return mechanicRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public MechanicResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Mechanic getEntity(Long id) {
        return mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanikas nerastas: " + id));
    }

    public MechanicResponse create(MechanicRequest req) {
        User user = null;
        if (req.getUserId() != null) {
            user = userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vartotojas nerastas: " + req.getUserId()));
        }
        Mechanic m = Mechanic.builder()
                .user(user)
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .specialization(req.getSpecialization())
                .phone(req.getPhone())
                .hourlyRate(req.getHourlyRate())
                .hireDate(req.getHireDate())
                .fireDate(req.getFireDate())
                .active(req.getActive() != null ? req.getActive() : true)
                .build();
        return toResponse(mechanicRepository.save(m));
    }

    public MechanicResponse update(Long id, MechanicRequest req) {
        Mechanic m = getEntity(id);
        if (req.getUserId() != null) {
            User user = userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vartotojas nerastas: " + req.getUserId()));
            m.setUser(user);
        }
        m.setFirstName(req.getFirstName());
        m.setLastName(req.getLastName());
        m.setSpecialization(req.getSpecialization());
        m.setPhone(req.getPhone());
        m.setHourlyRate(req.getHourlyRate());
        m.setHireDate(req.getHireDate());
        m.setFireDate(req.getFireDate());
        if (req.getActive() != null) m.setActive(req.getActive());
        return toResponse(mechanicRepository.save(m));
    }

    public void delete(Long id) {
        if (!mechanicRepository.existsById(id)) {
            throw new ResourceNotFoundException("Mechanikas nerastas: " + id);
        }
        mechanicRepository.deleteById(id);
    }

    private MechanicResponse toResponse(Mechanic m) {
        return MechanicResponse.builder()
                .id(m.getId())
                .userId(m.getUser() != null ? m.getUser().getId() : null)
                .firstName(m.getFirstName())
                .lastName(m.getLastName())
                .specialization(m.getSpecialization())
                .phone(m.getPhone())
                .hourlyRate(m.getHourlyRate())
                .hireDate(m.getHireDate())
                .fireDate(m.getFireDate())
                .active(m.getActive())
                .build();
    }
}