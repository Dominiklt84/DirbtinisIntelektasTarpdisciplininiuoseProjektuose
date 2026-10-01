package com.autoservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Naujo užsakymo sukūrimo užklausa. */
public class CreateOrderRequest {

    @NotNull(message = "Automobilio ID privalomas")
    private Long vehicleId;

    private Long employeeId;

    private String description;

    @PositiveOrZero(message = "Rida negali būti neigiama")
    private Integer mileageAtService;

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getMileageAtService() { return mileageAtService; }
    public void setMileageAtService(Integer mileageAtService) { this.mileageAtService = mileageAtService; }
}
