package com.edutech.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.dto.DriverDashboardDTO;
import com.edutech.entity.Driver;
import com.edutech.entity.Insurance;
import com.edutech.entity.MaintenanceRecord;
import com.edutech.entity.Vehicle;
import com.edutech.repository.DriverRepository;
import com.edutech.repository.InsuranceRepository;
import com.edutech.repository.MaintenanceRecordRepository;
import com.edutech.repository.VehicleRepository;

@Service
public class DriverPortalService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Autowired
    private InsuranceRepository insuranceRepository;

    public DriverDashboardDTO getDashboardData(String username) {

        DriverDashboardDTO dto = new DriverDashboardDTO();

        // 1. Find driver profile linked to this username
        Optional<Driver> driverOpt = driverRepository.findByUsername(username);

        if (driverOpt.isEmpty()) {
            dto.setProfileLinked(false);
            dto.setVehicleAssigned(false);
            dto.setHasMaintenanceRecords(false);
            dto.setHasInsurance(false);
            return dto;
        }

        Driver driver = driverOpt.get();
        dto.setProfileLinked(true);
        dto.setDriverId(driver.getDriverId());
        dto.setDriverName(driver.getDriverName());
        dto.setLicenseNumber(driver.getLicenseNumber());
        dto.setPhoneNumber(driver.getPhoneNumber());
        dto.setExperienceYears(driver.getExperienceYears());
        dto.setAddress(driver.getAddress());
        dto.setAvailabilityStatus(driver.getAvailabilityStatus());

        // 2. Find vehicle assigned to this driver
        List<Vehicle> vehicles = vehicleRepository.findByDriverDriverId(driver.getDriverId());

        if (vehicles.isEmpty()) {
            dto.setVehicleAssigned(false);
            dto.setHasMaintenanceRecords(false);
            dto.setHasInsurance(false);
            return dto;
        }

        Vehicle vehicle = vehicles.get(0); // primary vehicle
        dto.setVehicleAssigned(true);
        dto.setVehicleId(vehicle.getVehicleId());
        dto.setVehicleNumber(vehicle.getVehicleNumber());
        dto.setVehicleType(vehicle.getVehicleType());
        dto.setBrand(vehicle.getBrand());
        dto.setModel(vehicle.getModel());
        dto.setManufacturingYear(vehicle.getManufacturingYear());
        dto.setFuelType(vehicle.getFuelType());
        dto.setMileage(vehicle.getMileage());
        dto.setVehicleStatus(vehicle.getStatus());

        // 3. Find maintenance records for this vehicle
        List<MaintenanceRecord> records = maintenanceRecordRepository
                .findByVehicleVehicleIdOrderByServiceDateDesc(vehicle.getVehicleId());

        if (!records.isEmpty()) {
            dto.setHasMaintenanceRecords(true);
            dto.setTotalMaintenanceRecords(records.size());
            dto.setLastServiceDate(records.get(0).getServiceDate());
            dto.setLastServiceType(records.get(0).getServiceType());

            // Find next service date from any record
            for (MaintenanceRecord r : records) {
                if (r.getNextServiceDate() != null) {
                    dto.setNextServiceDate(r.getNextServiceDate());
                    break;
                }
            }
        } else {
            dto.setHasMaintenanceRecords(false);
        }

        // 4. Find insurance for this vehicle
        Optional<Insurance> insuranceOpt = insuranceRepository
                .findByVehicleVehicleId(vehicle.getVehicleId());

        if (insuranceOpt.isPresent()) {
            Insurance ins = insuranceOpt.get();
            dto.setHasInsurance(true);
            dto.setInsuranceProvider(ins.getProviderName());
            dto.setPolicyNumber(ins.getPolicyNumber());
            dto.setInsuranceStartDate(ins.getStartDate());
            dto.setInsuranceEndDate(ins.getEndDate());
            dto.setCoverageType(ins.getCoverageType());
            dto.setPremiumAmount(ins.getPremiumAmount());
        } else {
            dto.setHasInsurance(false);
        }

        return dto;
    }
}