package com.autoservice.service;

import com.autoservice.entity.*;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ServiceOrderService {

    /** Leistini būsenų perėjimai — apsauga nuo neteisingos eigos. */
    private static final Set<OrderStatus> FINAL_STATUSES =
            Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED);

    private final ServiceOrderRepository orderRepository;
    private final OrderPartRepository orderPartRepository;
    private final OrderServiceRepository orderServiceRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final VehicleService vehicleService;
    private final EmployeeService employeeService;
    private final PartService partService;
    private final ServiceTypeService serviceTypeService;

    /** PVM tarifas, pvz. 0.21 = 21%. Konfigūruojama application.properties faile. */
    @Value("${autoservice.vat-rate:0.21}")
    private BigDecimal vatRate;

    public ServiceOrderService(ServiceOrderRepository orderRepository,
                                OrderPartRepository orderPartRepository,
                                OrderServiceRepository orderServiceRepository,
                                OrderStatusHistoryRepository statusHistoryRepository,
                                VehicleService vehicleService,
                                EmployeeService employeeService,
                                PartService partService,
                                ServiceTypeService serviceTypeService) {
        this.orderRepository = orderRepository;
        this.orderPartRepository = orderPartRepository;
        this.orderServiceRepository = orderServiceRepository;
        this.statusHistoryRepository = statusHistoryRepository;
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

    public List<ServiceOrder> findByVehicle(Long vehicleId) {
        return orderRepository.findByVehicleId(vehicleId);
    }

    public List<ServiceOrder> findByClient(Long clientId) {
        return orderRepository.findByVehicleClientId(clientId);
    }

    public List<OrderStatusHistory> findStatusHistory(Long orderId) {
        findById(orderId);
        return statusHistoryRepository.findByOrderIdOrderByChangedAtAsc(orderId);
    }

    /** Sukuria naują užsakymą; jei nurodyta rida, ji taip pat užfiksuojama automobiliui. */
    @Transactional
    public ServiceOrder create(Long vehicleId, Long employeeId, String description, Integer mileageAtService) {
        Vehicle vehicle = vehicleService.findById(vehicleId);

        ServiceOrder order = new ServiceOrder();
        order.setVehicle(vehicle);
        if (employeeId != null) {
            order.setEmployee(employeeService.findById(employeeId));
        }
        order.setDescription(description);
        order.setStatus(OrderStatus.NEW);

        if (mileageAtService != null) {
            order.setMileageAtService(mileageAtService);
            vehicleService.updateMileage(vehicleId, mileageAtService);
        }

        ServiceOrder saved = orderRepository.save(order);
        recordStatusChange(saved, null, OrderStatus.NEW, order.getEmployee());
        return saved;
    }

    @Transactional
    public ServiceOrder updateStatus(Long orderId, OrderStatus newStatus, Long changedByEmployeeId) {
        ServiceOrder order = findById(orderId);
        OrderStatus oldStatus = order.getStatus();

        if (oldStatus == newStatus) {
            return order;
        }
        if (FINAL_STATUSES.contains(oldStatus)) {
            throw new IllegalArgumentException(
                    "Užsakymo būsenos '" + oldStatus + "' keisti nebegalima");
        }

        order.setStatus(newStatus);
        if (newStatus == OrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }

        Employee changedBy = changedByEmployeeId != null
                ? employeeService.findById(changedByEmployeeId)
                : order.getEmployee();

        ServiceOrder saved = orderRepository.save(order);
        recordStatusChange(saved, oldStatus, newStatus, changedBy);
        return saved;
    }

    @Transactional
    public ServiceOrder assignEmployee(Long orderId, Long employeeId) {
        ServiceOrder order = findById(orderId);
        order.setEmployee(employeeService.findById(employeeId));
        return orderRepository.save(order);
    }

    /** Prideda dalį prie užsakymo: nurašo sandėlio likutį ir perskaičiuoja kainą. */
    @Transactional
    public ServiceOrder addPart(Long orderId, Long partId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Kiekis turi būti didesnis už 0");
        }
        ServiceOrder order = requireEditable(findById(orderId));
        Part part = partService.findById(partId);

        partService.reduceStock(part, quantity);

        OrderPart orderPart = new OrderPart();
        orderPart.setOrder(order);
        orderPart.setPart(part);
        orderPart.setQuantity(quantity);
        orderPart.setUnitPrice(part.getPrice());   // kaina fiksuojama pridėjimo momentu
        orderPartRepository.save(orderPart);

        order.getOrderParts().add(orderPart);
        recalculateTotals(order);
        return orderRepository.save(order);
    }

    /** Pašalina dalį iš užsakymo ir grąžina kiekį į sandėlį. */
    @Transactional
    public ServiceOrder removePart(Long orderId, Long orderPartId) {
        ServiceOrder order = requireEditable(findById(orderId));
        OrderPart orderPart = orderPartRepository.findById(orderPartId)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymo dalis nerasta, id=" + orderPartId));

        if (!orderPart.getOrder().getId().equals(orderId)) {
            throw new IllegalArgumentException("Ši dalis nepriklauso nurodytam užsakymui");
        }

        partService.returnStock(orderPart.getPart(), orderPart.getQuantity());
        order.getOrderParts().removeIf(op -> op.getId().equals(orderPartId));
        orderPartRepository.delete(orderPart);

        recalculateTotals(order);
        return orderRepository.save(order);
    }

    /** Prideda atliktą paslaugą prie užsakymo. */
    @Transactional
    public ServiceOrder addService(Long orderId, Long serviceTypeId, BigDecimal customPrice) {
        ServiceOrder order = requireEditable(findById(orderId));
        ServiceType serviceType = serviceTypeService.findById(serviceTypeId);

        OrderService orderService = new OrderService();
        orderService.setOrder(order);
        orderService.setServiceType(serviceType);
        orderService.setPrice(customPrice != null ? customPrice : serviceType.getBasePrice());
        orderServiceRepository.save(orderService);

        order.getOrderServices().add(orderService);
        recalculateTotals(order);
        return orderRepository.save(order);
    }

    @Transactional
    public ServiceOrder removeService(Long orderId, Long orderServiceId) {
        ServiceOrder order = requireEditable(findById(orderId));
        OrderService orderService = orderServiceRepository.findById(orderServiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymo paslauga nerasta, id=" + orderServiceId));

        if (!orderService.getOrder().getId().equals(orderId)) {
            throw new IllegalArgumentException("Ši paslauga nepriklauso nurodytam užsakymui");
        }

        order.getOrderServices().removeIf(os -> os.getId().equals(orderServiceId));
        orderServiceRepository.delete(orderService);

        recalculateTotals(order);
        return orderRepository.save(order);
    }

    /** Pritaiko nuolaidą užsakymui ir perskaičiuoja galutinę kainą. */
    @Transactional
    public ServiceOrder applyDiscount(Long orderId, BigDecimal discountAmount) {
        if (discountAmount == null || discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Nuolaida negali būti neigiama");
        }
        ServiceOrder order = requireEditable(findById(orderId));

        BigDecimal subtotal = order.getSubtotalParts().add(order.getSubtotalServices());
        if (discountAmount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Nuolaida negali viršyti užsakymo sumos");
        }

        order.setDiscountAmount(discountAmount);
        recalculateTotals(order);
        return orderRepository.save(order);
    }

    /**
     * Perskaičiuoja visas užsakymo sumas:
     * dalys + paslaugos - nuolaida = bazė; PVM nuo bazės; total = bazė + PVM.
     */
    private void recalculateTotals(ServiceOrder order) {
        BigDecimal partsTotal = order.getOrderParts().stream()
                .map(op -> op.getUnitPrice().multiply(BigDecimal.valueOf(op.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal servicesTotal = order.getOrderServices().stream()
                .map(OrderService::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setSubtotalParts(scale(partsTotal));
        order.setSubtotalServices(scale(servicesTotal));

        BigDecimal netAmount = partsTotal.add(servicesTotal).subtract(order.getDiscountAmount());
        if (netAmount.compareTo(BigDecimal.ZERO) < 0) {
            netAmount = BigDecimal.ZERO;
        }

        BigDecimal tax = scale(netAmount.multiply(vatRate));
        order.setTaxAmount(tax);
        order.setTotalPrice(scale(netAmount.add(tax)));
    }

    private BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private ServiceOrder requireEditable(ServiceOrder order) {
        if (FINAL_STATUSES.contains(order.getStatus())) {
            throw new IllegalArgumentException(
                    "Užsakymo, kurio būsena '" + order.getStatus() + "', redaguoti nebegalima");
        }
        return order;
    }

    private void recordStatusChange(ServiceOrder order, OrderStatus oldStatus,
                                     OrderStatus newStatus, Employee changedBy) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        statusHistoryRepository.save(history);
    }
}
