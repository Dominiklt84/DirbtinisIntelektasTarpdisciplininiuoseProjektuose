package com.service.service;

import com.service.dto.CarRequest;
import com.service.dto.CarResponse;
import com.service.entity.Car;
import com.service.entity.Customer;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.CarRepository;
import com.service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    public List<CarResponse> findAll() {
        return carRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<CarResponse> findByCustomer(Long customerId) {
        return carRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public CarResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Car getEntity(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + id));
    }

    public CarResponse create(CarRequest req) {
        Customer customer = customerRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas: " + req.getCustomerId()));
        Car car = Car.builder()
                .customer(customer)
                .make(req.getMake())
                .model(req.getModel())
                .year(req.getYear())
                .licensePlate(req.getLicensePlate())
                .vin(req.getVin())
                .build();
        return toResponse(carRepository.save(car));
    }

    public CarResponse update(Long id, CarRequest req) {
        Car car = getEntity(id);
        Customer customer = customerRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas: " + req.getCustomerId()));
        car.setCustomer(customer);
        car.setMake(req.getMake());
        car.setModel(req.getModel());
        car.setYear(req.getYear());
        car.setLicensePlate(req.getLicensePlate());
        car.setVin(req.getVin());
        return toResponse(carRepository.save(car));
    }

    public void delete(Long id) {
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Automobilis nerastas: " + id);
        }
        carRepository.deleteById(id);
    }

    private CarResponse toResponse(Car car) {
        return CarResponse.builder()
                .id(car.getId())
                .customerId(car.getCustomer().getId())
                .customerFullName(car.getCustomer().getFirstName() + " " + car.getCustomer().getLastName())
                .make(car.getMake())
                .model(car.getModel())
                .year(car.getYear())
                .licensePlate(car.getLicensePlate())
                .vin(car.getVin())
                .build();
    }
}