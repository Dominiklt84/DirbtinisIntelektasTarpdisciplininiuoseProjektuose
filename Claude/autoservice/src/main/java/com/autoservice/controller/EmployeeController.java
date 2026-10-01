package com.autoservice.controller;

import com.autoservice.entity.Employee;
import com.autoservice.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<Employee> getAll(@RequestParam(defaultValue = "true") boolean onlyActive) {
        return employeeService.findAll(onlyActive);
    }

    @GetMapping("/{id}")
    public Employee getById(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    /** Darbuotojai, galintys atlikti nurodytą paslaugą. */
    @GetMapping("/by-service-type/{serviceTypeId}")
    public List<Employee> getByServiceType(@PathVariable Long serviceTypeId) {
        return employeeService.findByServiceType(serviceTypeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@Valid @RequestBody Employee employee) {
        return employeeService.create(employee);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id, @Valid @RequestBody Employee employee) {
        return employeeService.update(id, employee);
    }

    @PostMapping("/{id}/specializations/{serviceTypeId}")
    public Employee addSpecialization(@PathVariable Long id, @PathVariable Long serviceTypeId) {
        return employeeService.addSpecialization(id, serviceTypeId);
    }

    @DeleteMapping("/{id}/specializations/{serviceTypeId}")
    public Employee removeSpecialization(@PathVariable Long id, @PathVariable Long serviceTypeId) {
        return employeeService.removeSpecialization(id, serviceTypeId);
    }

    @PatchMapping("/{id}/deactivate")
    public Employee deactivate(@PathVariable Long id) {
        return employeeService.deactivate(id);
    }
}
