package com.edutech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.DriverDTO;
import com.edutech.entity.Driver;
import com.edutech.service.DriverService;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin("*")
public class DriverController {

    @Autowired
    private DriverService driverService;

    // 🆕 THIS MUST BE BEFORE /{id} — otherwise Spring treats "unlinked-accounts" as an ID
    @GetMapping("/unlinked-accounts")
    public ResponseEntity<List<String>> getUnlinkedDriverAccounts() {
        return ResponseEntity.ok(driverService.getUnlinkedDriverAccounts());
    }

    @PostMapping
    public ResponseEntity<DriverDTO> addDriver(@Valid @RequestBody Driver driver) {
        return ResponseEntity.status(201).body(driverService.addDriver(driver));
    }

    @GetMapping
    public ResponseEntity<List<DriverDTO>> getAllDrivers() {
        return ResponseEntity.ok(driverService.getAllDrivers());
    }

    // 🔽 /{id} MUST be AFTER /unlinked-accounts
    @GetMapping("/{id}")
    public ResponseEntity<DriverDTO> getDriverById(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.getDriverById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DriverDTO> updateDriver(
            @PathVariable Long id,
            @Valid @RequestBody Driver driver) {
        return ResponseEntity.ok(driverService.updateDriver(id, driver));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
        return ResponseEntity.ok("Driver deleted successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<DriverDTO>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(driverService.searchByName(name));
    }

    @GetMapping("/filter/availability")
    public ResponseEntity<List<DriverDTO>> filterByAvailability(@RequestParam String status) {
        return ResponseEntity.ok(driverService.filterByAvailability(status));
    }

    @GetMapping("/sort/experience")
    public ResponseEntity<List<DriverDTO>> sortByExperience(@RequestParam String order) {
        return ResponseEntity.ok(driverService.sortByExperience(order));
    }
}