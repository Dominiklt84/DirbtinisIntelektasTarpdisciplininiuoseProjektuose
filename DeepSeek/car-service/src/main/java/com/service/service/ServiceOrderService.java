package com.service.service;

import com.service.dto.*;
import com.service.entity.*;
import com.service.enums.OrderStatus;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceOrderService {

    private final ServiceOrderRepository orderRepository;
    private final CarRepository carRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final MechanicRepository mechanicRepository;
    private final PartRepository partRepository;
    private final OrderServiceRepository orderServiceRepository;
    private final OrderPartRepository orderPartRepository;
    private final UserRepository userRepository;

    public List<ServiceOrderResponse> findAll() {
        return orderRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ServiceOrderResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public ServiceOrder getEntity(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymas nerastas: " + id));
    }

    @Transactional
    public ServiceOrderResponse create(ServiceOrderRequest req) {
        Car car = carRepository.findByIdAndDeletedAtIsNull(req.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + req.getCarId()));

        ServiceOrder order = ServiceOrder.builder()
                .orderNumber(generateOrderNumber())
                .car(car)
                .status(req.getStatus() != null ? req.getStatus() : OrderStatus.NEW)
                .description(req.getDescription())
                .diagnosis(req.getDiagnosis())
                .mileageAtService(req.getMileageAtService())
                .scheduledAt(req.getScheduledAt())
                .estimatedCost(req.getEstimatedCost())
                .build();
        return toResponse(orderRepository.save(order));
    }

    public ServiceOrderResponse update(Long id, ServiceOrderRequest req) {
        ServiceOrder order = getEntity(id);
        if (req.getCarId() != null) {
            Car car = carRepository.findByIdAndDeletedAtIsNull(req.getCarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + req.getCarId()));
            order.setCar(car);
        }
        order.setDescription(req.getDescription());
        order.setDiagnosis(req.getDiagnosis());
        order.setMileageAtService(req.getMileageAtService());
        order.setScheduledAt(req.getScheduledAt());
        order.setEstimatedCost(req.getEstimatedCost());

        if (req.getStatus() != null && req.getStatus() != order.getStatus()) {
            order.setStatus(req.getStatus());
            if (req.getStatus() == OrderStatus.IN_PROGRESS && order.getStartedAt() == null) {
                order.setStartedAt(LocalDateTime.now());
            }
            if (req.getStatus() == OrderStatus.DONE && order.getCompletedAt() == null) {
                order.setCompletedAt(LocalDateTime.now());
            }
        }
        return toResponse(orderRepository.save(order));
    }

    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Užsakymas nerastas: " + id);
        }
        orderRepository.deleteById(id);
    }

    @Transactional
    public ServiceOrderResponse addServiceToOrder(Long orderId, OrderServiceRequest req) {
        ServiceOrder order = getEntity(orderId);
        ServiceItem service = serviceItemRepository.findById(req.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Paslauga nerasta: " + req.getServiceId()));

        Mechanic mechanic = null;
        if (req.getMechanicId() != null) {
            mechanic = mechanicRepository.findById(req.getMechanicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mechanikas nerastas: " + req.getMechanicId()));
        }

        OrderService os = OrderService.builder()
                .order(order)
                .service(service)
                .mechanic(mechanic)
                .hoursSpent(req.getHoursSpent())
                .price(service.getPrice())
                .notes(req.getNotes())
                .build();
        orderServiceRepository.save(os);
        recalculateTotal(order);
        return findById(orderId);
    }

    @Transactional
    public ServiceOrderResponse addPartToOrder(Long orderId, OrderPartRequest req) {
        ServiceOrder order = getEntity(orderId);
        Part part = partRepository.findById(req.getPartId())
                .orElseThrow(() -> new ResourceNotFoundException("Dalis nerasta: " + req.getPartId()));

        if (part.getStockQuantity() != null && part.getStockQuantity() < req.getQuantity()) {
            throw new RuntimeException("Nepakanka dalių sandėlyje: " + part.getName() +
                    " (turima: " + part.getStockQuantity() + ")");
        }

        OrderPart op = OrderPart.builder()
                .order(order)
                .part(part)
                .quantity(req.getQuantity())
                .unitPrice(part.getSellPrice())
                .notes(req.getNotes())
                .build();
        orderPartRepository.save(op);

        if (part.getStockQuantity() != null) {
            part.setStockQuantity(part.getStockQuantity() - req.getQuantity());
            partRepository.save(part);
        }

        recalculateTotal(order);
        return findById(orderId);
    }

    @Transactional
    public void removeServiceFromOrder(Long orderId, Long orderServiceId) {
        ServiceOrder order = getEntity(orderId);
        OrderService os = orderServiceRepository.findById(orderServiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymo paslauga nerasta: " + orderServiceId));
        orderServiceRepository.delete(os);
        recalculateTotal(order);
    }

    @Transactional
    public void removePartFromOrder(Long orderId, Long orderPartId) {
        ServiceOrder order = getEntity(orderId);
        OrderPart op = orderPartRepository.findById(orderPartId)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymo dalis nerasta: " + orderPartId));

        Part part = op.getPart();
        if (part.getStockQuantity() != null) {
            part.setStockQuantity(part.getStockQuantity() + op.getQuantity());
            partRepository.save(part);
        }

        orderPartRepository.delete(op);
        recalculateTotal(order);
    }

    @Transactional
    public ServiceOrderResponse markAsPaid(Long orderId) {
        ServiceOrder order = getEntity(orderId);
        order.setPaid(true);
        return toResponse(orderRepository.save(order));
    }

    private void recalculateTotal(ServiceOrder order) {
        List<OrderService> services = orderServiceRepository.findByOrderId(order.getId());
        List<OrderPart> parts = orderPartRepository.findByOrderId(order.getId());

        BigDecimal servicesTotal = services.stream()
                .map(OrderService::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal partsTotal = parts.stream()
                .map(p -> p.getUnitPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalCost(servicesTotal.add(partsTotal));
        orderRepository.save(order);
    }

    private String generateOrderNumber() {
        int year = Year.now().getValue();
        long count = orderRepository.count() + 1;
        String candidate = String.format("SO-%d-%04d", year, count);
        // apsauga nuo kolizijų
        while (orderRepository.existsByOrderNumber(candidate)) {
            count++;
            candidate = String.format("SO-%d-%04d", year, count);
        }
        return candidate;
    }

    private ServiceOrderResponse toResponse(ServiceOrder order) {
        List<OrderServiceResponse> services = orderServiceRepository.findByOrderId(order.getId())
                .stream()
                .map(os -> OrderServiceResponse.builder()
                        .id(os.getId())
                        .serviceId(os.getService().getId())
                        .serviceName(os.getService().getName())
                        .mechanicId(os.getMechanic() != null ? os.getMechanic().getId() : null)
                        .mechanicName(os.getMechanic() != null
                                ? os.getMechanic().getFirstName() + " " + os.getMechanic().getLastName()
                                : null)
                        .hoursSpent(os.getHoursSpent())
                        .price(os.getPrice())
                        .notes(os.getNotes())
                        .build())
                .collect(Collectors.toList());

        List<OrderPartResponse> parts = orderPartRepository.findByOrderId(order.getId())
                .stream()
                .map(op -> OrderPartResponse.builder()
                        .id(op.getId())
                        .partId(op.getPart().getId())
                        .partName(op.getPart().getName())
                        .quantity(op.getQuantity())
                        .unitPrice(op.getUnitPrice())
                        .notes(op.getNotes())
                        .build())
                .collect(Collectors.toList());

        Car car = order.getCar();
        String carInfo = car.getMake() + " " + car.getModel() + " (" + car.getLicensePlate() + ")";

        return ServiceOrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .carId(car.getId())
                .carInfo(carInfo)
                .status(order.getStatus())
                .description(order.getDescription())
                .diagnosis(order.getDiagnosis())
                .mileageAtService(order.getMileageAtService())
                .scheduledAt(order.getScheduledAt())
                .startedAt(order.getStartedAt())
                .completedAt(order.getCompletedAt())
                .estimatedCost(order.getEstimatedCost())
                .totalCost(order.getTotalCost())
                .paid(order.getPaid())
                .createdById(order.getCreatedBy() != null ? order.getCreatedBy().getId() : null)
                .createdByName(order.getCreatedBy() != null ? order.getCreatedBy().getUsername() : null)
                .createdAt(order.getCreatedAt())
                .orderServices(services)
                .orderParts(parts)
                .build();
    }
}