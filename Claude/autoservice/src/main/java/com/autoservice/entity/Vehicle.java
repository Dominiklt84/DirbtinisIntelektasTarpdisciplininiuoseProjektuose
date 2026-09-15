package com.autoservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "vehicle")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String make;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String model;

    @Column(name = "manufacture_year")
    private Short manufactureYear;

    @Column(length = 17, unique = true)
    private String vin;

    @NotBlank
    @Column(name = "license_plate", nullable = false, length = 15, unique = true)
    private String licensePlate;

    @Column(length = 30)
    private String color;

    public Vehicle() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Short getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(Short manufactureYear) { this.manufactureYear = manufactureYear; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
