package com.edutech.dto;

import java.time.LocalDate;

public class DriverDashboardDTO {

    // Driver profile
    private boolean profileLinked;
    private Long driverId;
    private String driverName;
    private String licenseNumber;
    private String phoneNumber;
    private int experienceYears;
    private String address;
    private String availabilityStatus;

    // Vehicle
    private boolean vehicleAssigned;
    private Long vehicleId;
    private String vehicleNumber;
    private String vehicleType;
    private String brand;
    private String model;
    private int manufacturingYear;
    private String fuelType;
    private double mileage;
    private String vehicleStatus;

    // Maintenance
    private boolean hasMaintenanceRecords;
    private LocalDate lastServiceDate;
    private LocalDate nextServiceDate;
    private String lastServiceType;
    private int totalMaintenanceRecords;

    // Insurance
    private boolean hasInsurance;
    private String insuranceProvider;
    private String policyNumber;
    private LocalDate insuranceStartDate;
    private LocalDate insuranceEndDate;
    private String coverageType;
    private double premiumAmount;

    public DriverDashboardDTO() {}

    // ── Profile ──
    public boolean isProfileLinked() { return profileLinked; }
    public void setProfileLinked(boolean profileLinked) { this.profileLinked = profileLinked; }

    public Long getDriverId() { return driverId; }
    public void setDriverId(Long driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    // ── Vehicle ──
    public boolean isVehicleAssigned() { return vehicleAssigned; }
    public void setVehicleAssigned(boolean vehicleAssigned) { this.vehicleAssigned = vehicleAssigned; }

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

    public String getVehicleStatus() { return vehicleStatus; }
    public void setVehicleStatus(String vehicleStatus) { this.vehicleStatus = vehicleStatus; }

    // ── Maintenance ──
    public boolean isHasMaintenanceRecords() { return hasMaintenanceRecords; }
    public void setHasMaintenanceRecords(boolean hasMaintenanceRecords) { this.hasMaintenanceRecords = hasMaintenanceRecords; }

    public LocalDate getLastServiceDate() { return lastServiceDate; }
    public void setLastServiceDate(LocalDate lastServiceDate) { this.lastServiceDate = lastServiceDate; }

    public LocalDate getNextServiceDate() { return nextServiceDate; }
    public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }

    public String getLastServiceType() { return lastServiceType; }
    public void setLastServiceType(String lastServiceType) { this.lastServiceType = lastServiceType; }

    public int getTotalMaintenanceRecords() { return totalMaintenanceRecords; }
    public void setTotalMaintenanceRecords(int totalMaintenanceRecords) { this.totalMaintenanceRecords = totalMaintenanceRecords; }

    // ── Insurance ──
    public boolean isHasInsurance() { return hasInsurance; }
    public void setHasInsurance(boolean hasInsurance) { this.hasInsurance = hasInsurance; }

    public String getInsuranceProvider() { return insuranceProvider; }
    public void setInsuranceProvider(String insuranceProvider) { this.insuranceProvider = insuranceProvider; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public LocalDate getInsuranceStartDate() { return insuranceStartDate; }
    public void setInsuranceStartDate(LocalDate insuranceStartDate) { this.insuranceStartDate = insuranceStartDate; }

    public LocalDate getInsuranceEndDate() { return insuranceEndDate; }
    public void setInsuranceEndDate(LocalDate insuranceEndDate) { this.insuranceEndDate = insuranceEndDate; }

    public String getCoverageType() { return coverageType; }
    public void setCoverageType(String coverageType) { this.coverageType = coverageType; }

    public double getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(double premiumAmount) { this.premiumAmount = premiumAmount; }
}