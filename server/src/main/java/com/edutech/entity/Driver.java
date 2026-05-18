package com.edutech.entity;

import javax.persistence.*;
import javax.validation.constraints.*;

@Entity
public class Driver {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long driverId;

     @NotBlank
     private String driverName;

     @NotBlank
     @Column(unique = true)
     private String licenseNumber;

     @NotBlank
     @Pattern(regexp = "\\d{10}")
     private String phoneNumber;

     @Min(0)
     private int experienceYears;

     @NotBlank
     private String address;

     @NotBlank
     private String availabilityStatus;

     private String username;
     private String companyName; // 🆕

     public Driver() {}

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
     public void setAvailabilityStatus(String s) { this.availabilityStatus = s; }
     public String getUsername() { return username; }
     public void setUsername(String username) { this.username = username; }
     public String getCompanyName() { return companyName; }                    // 🆕
     public void setCompanyName(String companyName) { this.companyName = companyName; } // 🆕
}