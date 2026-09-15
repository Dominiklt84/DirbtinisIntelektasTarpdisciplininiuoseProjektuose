package com.autoservice.service;

import com.autoservice.entity.*;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.OrderPartRepository;
import com.autoservice.repository.OrderServiceRepository;
import com.autoservice.repository.ServiceOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceOrderService {

    private final ServiceOrderRepository orderRepository;
    private final OrderPartRepository orderPartRepository;
    private final OrderServiceRepository orderServiceRepository;
    private final VehicleService vehicleService;
    private final EmployeeService employeeService;
    private final PartService partService;
    private final ServiceTypeService serviceTypeService;

    public ServiceOrderService(ServiceOrderRepository orderRepository,
                                OrderPartRepository orderPartRepository,
                                OrderServiceRepository orderServiceRepository,
                                VehicleService vehicleService,
                                EmployeeService employeeService,
                                PartService partService,
                                ServiceTypeService serviceTypeService) {
        this.orderRepository = orderRepository;
        this.orderPartRepository = orderPartRepository;
        this.orderServiceRepository = orderServiceRepository;
        this.vehicleService = vehicleService;
        this.employeeService = employeeService;
        this.partService = partService;
        this.serviceTypeService = serviceTypeService;
    }

    public List<ServiceOrder> findAll() {
        return orderRepository.findAll();
    }

    public ServiceOrder findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymas nerastas, id=" + id));
    }

    public List<ServiceOrder> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    /** Sukuria nauja uzsakyma konkrečiam automobiliui. */
    public ServiceOrder create(Long vehicleId, Long employeeId, String description) {
        ServiceOrder order = new ServiceOrder();
        order.setVehicle(vehicleService.findById(vehicleId));
        if (employeeId != null) {
            order.setEmployee(employeeService.findById(employeeId));
        }
        order.setDescription(description);
        order.setStatus(OrderStatus.NEW);
        return orderRepository.save(order);
    }

    public ServiceOrder updateStatus(Long orderId, OrderStatus status) {
        ServiceOrder order = findById(orderId);
        order.setStatus(status);
        if (status == OrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }
        return orderRepository.save(order);
    }

    /**
     * Prideda dali prie uzsakymo, sumazina sandelio likuti ir perskaiciuoja bendra kaina.
     */
    @Transactional
    public ServiceOrder addPart(Long orderId, Long partId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Kiekis turi buti didesnis uz 0");
        }
        ServiceOrder order = findById(orderId);
        Part part = partService.findById(partId);

        if (part.getQuantityInStock() < quantity) {
            throw new IllegalArgumentException("Nepakanka dalies '" + part.getName() + "' sandelyje");
        }
        part.setQuantityInStock(part.getQuantityInStock() - quantity);

        OrderPart orderPart = new OrderPart();
        orderPart.setOrder(order);
        orderPart.setPart(part);
        orderPart.setQuantity(quantity);
        orderPart.setUnitPrice(part.getPrice());
        orderPartRepository.save(orderPart);

        order.getOrderParts().add(orderPart);
        recalculateTotal(order);
        return orderRepository.save(order);
    }

    /** Prideda atlikta paslauga prie uzsakymo ir perskaiciuoja bendra kaina. */
    @Transactional
    public ServiceOrder addService(Long orderId, Long serviceTypeId) {
        ServiceOrder order = findById(orderId);
        ServiceType serviceType = serviceTypeService.findById(serviceTypeId);

        OrderService orderService = new OrderService();
        orderService.setOrder(order);
        orderService.setServiceType(serviceType);
        orderService.setPrice(serviceType.getBasePrice());
        orderServiceRepository.save(orderService);

        order.getOrderServices().add(orderService);
        recalculateTotal(order);
        return orderRepository.save(order);
    }

    private void recalculateTotal(ServiceOrder order) {
        BigDecimal partsTotal = order.getOrderParts().stream()
                .map(op -> op.getUnitPrice().multiply(BigDecimal.valueOf(op.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal servicesTotal = order.getOrderServices().stream()
                .map(OrderService::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalPrice(partsTotal.add(servicesTotal));
    }

    public void delete(Long id) {
        ServiceOrder existing = findById(id);
        orderRepository.delete(existing);
    }
}
