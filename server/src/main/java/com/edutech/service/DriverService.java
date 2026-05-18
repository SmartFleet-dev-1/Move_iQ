package com.edutech.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.dto.DriverDTO;
import com.edutech.entity.Driver;
import com.edutech.entity.Role;
import com.edutech.entity.User;
import com.edutech.exception.DuplicateResourceException;
import com.edutech.exception.ResourceNotFoundException;
import com.edutech.repository.DriverRepository;
import com.edutech.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DriverService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private UserRepository userRepository;

    private DriverDTO mapToDTO(Driver d) {
        DriverDTO dto = new DriverDTO();

        dto.setDriverId(d.getDriverId());
        dto.setDriverName(d.getDriverName());
        dto.setLicenseNumber(d.getLicenseNumber());
        dto.setPhoneNumber(d.getPhoneNumber());
        dto.setExperienceYears(d.getExperienceYears());
        dto.setAddress(d.getAddress());
        dto.setAvailabilityStatus(d.getAvailabilityStatus());

        return dto;
    }

    public DriverDTO addDriver(Driver driver) {
        if (driverRepository.existsByLicenseNumber(driver.getLicenseNumber())) {
            throw new DuplicateResourceException("licenseNumber already exists");
        }
        return mapToDTO(driverRepository.save(driver));
    }

    public List<DriverDTO> getAllDrivers() {
        return driverRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public DriverDTO getDriverById(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        return mapToDTO(driver);
    }

    public DriverDTO updateDriver(Long id, Driver updated) {
        Driver existing = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));

        if (!existing.getLicenseNumber().equals(updated.getLicenseNumber())) {
            if (driverRepository.existsByLicenseNumber(updated.getLicenseNumber())) {
                throw new DuplicateResourceException("licenseNumber already exists");
            }
        }

        existing.setDriverName(updated.getDriverName());
        existing.setLicenseNumber(updated.getLicenseNumber());
        existing.setPhoneNumber(updated.getPhoneNumber());
        existing.setExperienceYears(updated.getExperienceYears());
        existing.setAddress(updated.getAddress());
        existing.setAvailabilityStatus(updated.getAvailabilityStatus());

        // preserve username if updating
        if (updated.getUsername() != null) {
            existing.setUsername(updated.getUsername());
        }

        return mapToDTO(driverRepository.save(existing));
    }

    public void deleteDriver(Long id) {
        Driver d = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        driverRepository.delete(d);
    }

    public List<DriverDTO> searchByName(String name) {
        return driverRepository.findByNameIgnoreCase(name)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DriverDTO> filterByAvailability(String status) {
        return driverRepository.findByAvailabilityStatus(status)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DriverDTO> sortByExperience(String order) {
        List<Driver> list;

        if ("desc".equalsIgnoreCase(order)) {
            list = driverRepository.findAllSortedByExperienceDesc();
        } else {
            list = driverRepository.findAllSortedByExperienceAsc();
        }

        return list.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // 🆕 Get unlinked DRIVER role accounts
    public List<String> getUnlinkedDriverAccounts() {

        List<User> driverUsers = userRepository.findByRole(Role.DRIVER);

        List<String> linkedUsernames = driverRepository.findAll()
                .stream()
                .map(Driver::getUsername)
                .filter(u -> u != null && !u.isEmpty())
                .collect(Collectors.toList());

        return driverUsers.stream()
                .map(User::getUsername)
                .filter(u -> !linkedUsernames.contains(u))
                .collect(Collectors.toList());
    }
}