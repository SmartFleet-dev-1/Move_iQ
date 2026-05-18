package com.edutech.entity;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Vehicle {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long vehicleId;

     @NotBlank
     @Column(unique = true)
     private String vehicleNumber;

     @NotBlank
     String vehicleType;

     @NotBlank
     private String brand;

     @NotBlank
     private String model;

     @Min(1900) @Max(2100)
     private int manufacturingYear;

     @NotBlank
     private String fuelType;

     @Min(0)
     private double mileage;

     @NotBlank
     private String status;

     private String companyName; // 🆕

     @ManyToOne(fetch = FetchType.EAGER)
     @JoinColumn(name = "driver_id")
     private Driver driver;

     @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
     private List<MaintenanceRecord> maintenanceRecords = new ArrayList<>();

     @OneToOne(mappedBy = "vehicle", cascade = CascadeType.ALL)
     private Insurance insurance;

     public Vehicle() {}

     public Long getVehicleId() { return vehicleId; }
     public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
     public String getVehicleNumber() { return vehicleNumber; }
     public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
     public String getVehicleType() { return vehicleType; }
     public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
     public String getBrand() { return brand; }
     public void setBrand(String brand) { this.brand = brand; }
     public String getModel() { return model; }
     public void setModel(String model) { this.model = model; }
     public int getManufacturingYear() { return manufacturingYear; }
     public void setManufacturingYear(int manufacturingYear) { this.manufacturingYear = manufacturingYear; }
     public String getFuelType() { return fuelType; }
     public void setFuelType(String fuelType) { this.fuelType = fuelType; }
     public double getMileage() { return mileage; }
     public void setMileage(double mileage) { this.mileage = mileage; }
     public String getStatus() { return status; }
     public void setStatus(String status) { this.status = status; }
     public String getCompanyName() { return companyName; }                    // 🆕
     public void setCompanyName(String companyName) { this.companyName = companyName; } // 🆕
     public Driver getDriver() { return driver; }
     public void setDriver(Driver driver) { this.driver = driver; }
     public List<MaintenanceRecord> getMaintenanceRecords() { return maintenanceRecords; }
     public void setMaintenanceRecords(List<MaintenanceRecord> r) { this.maintenanceRecords = r; }
     public Insurance getInsurance() { return insurance; }
     public void setInsurance(Insurance insurance) { this.insurance = insurance; }
}