package com.autoservice.service;

import com.autoservice.entity.Employee;
import com.autoservice.entity.ServiceType;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ServiceTypeService serviceTypeService;

    public EmployeeService(EmployeeRepository employeeRepository, ServiceTypeService serviceTypeService) {
        this.employeeRepository = employeeRepository;
        this.serviceTypeService = serviceTypeService;
    }

    public List<Employee> findAll(boolean onlyActive) {
        return onlyActive ? employeeRepository.findByActiveTrue() : employeeRepository.findAll();
    }

    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Darbuotojas nerastas, id=" + id));
    }

    /** Darbuotojai, turintys nurodytos paslaugos specializaciją. */
    public List<Employee> findByServiceType(Long serviceTypeId) {
        return employeeRepository.findByServiceTypesIdAndActiveTrue(serviceTypeId);
    }

    public Employee create(Employee employee) {
        employee.setActive(true);
        return employeeRepository.save(employee);
    }

    public Employee update(Long id, Employee data) {
        Employee existing = findById(id);
        existing.setFirstName(data.getFirstName());
        existing.setLastName(data.getLastName());
        existing.setPosition(data.getPosition());
        existing.setPhone(data.getPhone());
        existing.setEmail(data.getEmail());
        return employeeRepository.save(existing);
    }

    public Employee addSpecialization(Long employeeId, Long serviceTypeId) {
        Employee employee = findById(employeeId);
        ServiceType serviceType = serviceTypeService.findById(serviceTypeId);
        employee.getServiceTypes().add(serviceType);
        return employeeRepository.save(employee);
    }

    public Employee removeSpecialization(Long employeeId, Long serviceTypeId) {
        Employee employee = findById(employeeId);
        employee.getServiceTypes().removeIf(st -> st.getId().equals(serviceTypeId));
        return employeeRepository.save(employee);
    }

    public Employee deactivate(Long id) {
        Employee existing = findById(id);
        existing.setActive(false);
        return employeeRepository.save(existing);
    }
}
