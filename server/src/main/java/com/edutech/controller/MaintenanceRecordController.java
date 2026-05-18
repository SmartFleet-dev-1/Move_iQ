package com.edutech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.MaintenanceRecordDTO;
import com.edutech.entity.MaintenanceRecord;
import com.edutech.service.MaintenanceRecordService;
import com.edutech.service.UserService;
import com.edutech.service.VehicleService;

import javax.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/maintenance")
@CrossOrigin("*")
public class MaintenanceRecordController {

    @Autowired
    private MaintenanceRecordService service;

    @Autowired
    private UserService userService; // 🆕

    @Autowired
    private VehicleService vehicleService; // 🆕

    // 🆕 Helper — get vehicle IDs belonging to this admin's company
    private Set<Long> getCompanyVehicleIds(Principal principal) {
        String companyName = userService.getCompanyForUser(principal.getName());
        return vehicleService.getVehicleIdsByCompany(companyName);
    }

    // POST
    @PostMapping
    public ResponseEntity<MaintenanceRecordDTO> addRecord(
            @RequestParam Long vehicleId,
            @Valid @RequestBody MaintenanceRecord record) {
        return ResponseEntity.status(201).body(service.addRecord(record, vehicleId));
    }

    // GET all — filtered by company
    @GetMapping
    public ResponseEntity<List<MaintenanceRecordDTO>> getAllRecords(Principal principal) {
        return ResponseEntity.ok(service.getAllRecordsByCompany(getCompanyVehicleIds(principal))); // 🆕
    }

    // GET by id
    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceRecordDTO> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRecordById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceRecordDTO> updateRecord(
            @PathVariable Long id,
            @RequestParam Long vehicleId,
            @Valid @RequestBody MaintenanceRecord record) {
        return ResponseEntity.ok(service.updateRecord(id, record, vehicleId));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecord(@PathVariable Long id) {
        service.deleteRecord(id);
        return ResponseEntity.ok("Maintenance record deleted successfully");
    }

    // SEARCH by type — filtered
    @GetMapping("/search")
    public ResponseEntity<List<MaintenanceRecordDTO>> searchByServiceType(
            @RequestParam String serviceType, Principal principal) {
        return ResponseEntity.ok(service.searchByServiceTypeByCompany(serviceType, getCompanyVehicleIds(principal))); // 🆕
    }

    // FILTER by date — filtered
    @GetMapping("/filter/date")
    public ResponseEntity<List<MaintenanceRecordDTO>> filterByDate(
            @RequestParam String date, Principal principal) {
        return ResponseEntity.ok(service.filterByServiceDateByCompany(
                LocalDate.parse(date), getCompanyVehicleIds(principal))); // 🆕
    }

    // SORT by cost — filtered
    @GetMapping("/sort/cost")
    public ResponseEntity<List<MaintenanceRecordDTO>> sortByCost(
            @RequestParam String order, Principal principal) {
        return ResponseEntity.ok(service.sortByServiceCostByCompany(order, getCompanyVehicleIds(principal))); // 🆕
    }

    // GET by vehicle
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<MaintenanceRecordDTO>> getRecordsByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(service.getRecordsByVehicle(vehicleId));
    }
}