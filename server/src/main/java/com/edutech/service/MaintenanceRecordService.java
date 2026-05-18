package com.edutech.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.dto.MaintenanceRecordDTO;
import com.edutech.entity.MaintenanceRecord;
import com.edutech.entity.Vehicle;
import com.edutech.exception.InvalidDataException;
import com.edutech.exception.ResourceNotFoundException;
import com.edutech.repository.MaintenanceRecordRepository;
import com.edutech.repository.VehicleRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MaintenanceRecordService {

    @Autowired
    private MaintenanceRecordRepository maintenanceRepo;

    @Autowired
    private VehicleRepository vehicleRepo;

    private MaintenanceRecordDTO mapToDTO(MaintenanceRecord m) {
        MaintenanceRecordDTO dto = new MaintenanceRecordDTO();
        dto.setMaintenanceId(m.getMaintenanceId());
        dto.setServiceDate(m.getServiceDate());
        dto.setServiceType(m.getServiceType());
        dto.setServiceCenter(m.getServiceCenter());
        dto.setServiceCost(m.getServiceCost());
        dto.setNextServiceDate(m.getNextServiceDate());
        dto.setRemarks(m.getRemarks());
        if (m.getVehicle() != null) {
            dto.setVehicleId(m.getVehicle().getVehicleId());
            dto.setVehicleNumber(m.getVehicle().getVehicleNumber());
        }
        return dto;
    }

    // ── Original methods (kept for tests) ──

    public MaintenanceRecordDTO addRecord(MaintenanceRecord record, Long vehicleId) {
        Vehicle v = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        if (record.getServiceDate() != null && record.getServiceDate().isAfter(LocalDate.now())) {
            throw new InvalidDataException("Service date cannot be in the future");
        }
        record.setVehicle(v);
        return mapToDTO(maintenanceRepo.save(record));
    }

    public List<MaintenanceRecordDTO> getAllRecords() {
        return maintenanceRepo.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public MaintenanceRecordDTO getRecordById(Long id) {
        MaintenanceRecord m = maintenanceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found"));
        return mapToDTO(m);
    }

    public MaintenanceRecordDTO updateRecord(Long id, MaintenanceRecord updated, Long vehicleId) {
        MaintenanceRecord existing = maintenanceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found"));
        Vehicle v = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        if (updated.getServiceDate() != null && updated.getServiceDate().isAfter(LocalDate.now())) {
            throw new InvalidDataException("Service date cannot be in the future");
        }
        existing.setServiceDate(updated.getServiceDate());
        existing.setServiceType(updated.getServiceType());
        existing.setServiceCenter(updated.getServiceCenter());
        existing.setServiceCost(updated.getServiceCost());
        existing.setNextServiceDate(updated.getNextServiceDate());
        existing.setRemarks(updated.getRemarks());
        existing.setVehicle(v);
        return mapToDTO(maintenanceRepo.save(existing));
    }

    public void deleteRecord(Long id) {
        MaintenanceRecord existing = maintenanceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found"));
        maintenanceRepo.delete(existing);
    }

    public List<MaintenanceRecordDTO> searchByServiceType(String serviceType) {
        return maintenanceRepo.findByServiceType(serviceType).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MaintenanceRecordDTO> filterByServiceDate(LocalDate date) {
        return maintenanceRepo.findByServiceDate(date).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MaintenanceRecordDTO> sortByServiceCost(String order) {
        List<MaintenanceRecord> list = "desc".equalsIgnoreCase(order)
                ? maintenanceRepo.findAllSortedByCostDesc()
                : maintenanceRepo.findAllSortedByCostAsc();
        return list.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MaintenanceRecordDTO> getRecordsByVehicle(Long vehicleId) {
        return maintenanceRepo.findByVehicleId(vehicleId).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    // ── 🆕 Company-filtered methods ──

    public List<MaintenanceRecordDTO> getAllRecordsByCompany(Set<Long> vehicleIds) {
        return maintenanceRepo.findAll().stream()
                .filter(m -> m.getVehicle() != null && vehicleIds.contains(m.getVehicle().getVehicleId()))
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MaintenanceRecordDTO> searchByServiceTypeByCompany(String serviceType, Set<Long> vehicleIds) {
        return maintenanceRepo.findByServiceType(serviceType).stream()
                .filter(m -> m.getVehicle() != null && vehicleIds.contains(m.getVehicle().getVehicleId()))
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MaintenanceRecordDTO> filterByServiceDateByCompany(LocalDate date, Set<Long> vehicleIds) {
        return maintenanceRepo.findByServiceDate(date).stream()
                .filter(m -> m.getVehicle() != null && vehicleIds.contains(m.getVehicle().getVehicleId()))
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MaintenanceRecordDTO> sortByServiceCostByCompany(String order, Set<Long> vehicleIds) {
        List<MaintenanceRecord> list = "desc".equalsIgnoreCase(order)
                ? maintenanceRepo.findAllSortedByCostDesc()
                : maintenanceRepo.findAllSortedByCostAsc();
        return list.stream()
                .filter(m -> m.getVehicle() != null && vehicleIds.contains(m.getVehicle().getVehicleId()))
                .map(this::mapToDTO).collect(Collectors.toList());
    }
}