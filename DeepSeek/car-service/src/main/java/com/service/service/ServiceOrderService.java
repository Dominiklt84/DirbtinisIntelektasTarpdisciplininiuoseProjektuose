package com.service.service;

import com.service.dto.*;
import com.service.entity.*;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceOrderService {

    private final ServiceOrderRepository orderRepository;
    private final CarRepository carRepository;
    private final ServiceRepository serviceRepository;
    private final MechanicRepository mechanicRepository;
    private final PartRepository partRepository;
    private final OrderServiceRepository orderServiceRepository;
    private final OrderPartRepository orderPartRepository;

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

    public ServiceOrderResponse create(ServiceOrderRequest req) {
        Car car = carRepository.findById(req.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + req.getCarId()));
        ServiceOrder order = ServiceOrder.builder()
                .car(car)
                .description(req.getDescription())
                .status(req.getStatus() != null ? req.getStatus() : "NEW")
                .build();
        return toResponse(orderRepository.save(order));
    }

    public ServiceOrderResponse update(Long id, ServiceOrderRequest req) {
        ServiceOrder order = getEntity(id);
        if (req.getCarId() != null) {
            Car car = carRepository.findById(req.getCarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Automobilis nerastas: " + req.getCarId()));
            order.setCar(car);
        }
        order.setDescription(req.getDescription());
        if (req.getStatus() != null) {
            order.setStatus(req.getStatus());
            if ("DONE".equals(req.getStatus()) && order.getCompletedAt() == null) {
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
        com.service.entity.Service service = serviceRepository.findById(req.getServiceId())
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
                .build();
        orderServiceRepository.save(os);
        recalculateTotal(order);
        return toResponse(order);
    }

    @Transactional
    public ServiceOrderResponse addPartToOrder(Long orderId, OrderPartRequest req) {
        ServiceOrder order = getEntity(orderId);
        Part part = partRepository.findById(req.getPartId())
                .orElseThrow(() -> new ResourceNotFoundException("Dalis nerasta: " + req.getPartId()));

        if (part.getStockQuantity() != null && part.getStockQuantity() < req.getQuantity()) {
            throw new RuntimeException("Nepakanka dalių sandėlyje: " + part.getName());
        }

        OrderPart op = OrderPart.builder()
                .order(order)
                .part(part)
                .quantity(req.getQuantity())
                .unitPrice(part.getPrice())
                .build();
        orderPartRepository.save(op);

        if (part.getStockQuantity() != null) {
            part.setStockQuantity(part.getStockQuantity() - req.getQuantity());
            partRepository.save(part);
        }

        recalculateTotal(order);
        return toResponse(order);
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

        // Grąžiname į sandėlį
        Part part = op.getPart();
        if (part.getStockQuantity() != null) {
            part.setStockQuantity(part.getStockQuantity() + op.getQuantity());
            partRepository.save(part);
        }

        orderPartRepository.delete(op);
        recalculateTotal(order);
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
                        .build())
                .collect(Collectors.toList());

        Car car = order.getCar();
        String carInfo = car.getMake() + " " + car.getModel() + " (" + car.getLicensePlate() + ")";

        return ServiceOrderResponse.builder()
                .id(order.getId())
                .carId(car.getId())
                .carInfo(carInfo)
                .status(order.getStatus())
                .description(order.getDescription())
                .createdAt(order.getCreatedAt())
                .completedAt(order.getCompletedAt())
                .totalCost(order.getTotalCost())
                .orderServices(services)
                .orderParts(parts)
                .build();
    }
}