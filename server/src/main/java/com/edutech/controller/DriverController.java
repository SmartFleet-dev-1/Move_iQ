package com.edutech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.DriverDTO;
import com.edutech.entity.Driver;
import com.edutech.service.DriverService;
import com.edutech.service.UserService;

import javax.validation.Valid;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin("*")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @Autowired
    private UserService userService;

    // Helper
    private String getCompany(Principal principal) {
        return userService.getCompanyForUser(principal.getName());
    }

    // ✅ FIXED — filtered by company, MUST be before /{id}
    @GetMapping("/unlinked-accounts")
    public ResponseEntity<List<String>> getUnlinkedDriverAccounts(Principal principal) {
        return ResponseEntity.ok(driverService.getUnlinkedDriverAccounts(getCompany(principal)));
    }

    // POST — auto-tag with company
    @PostMapping
    public ResponseEntity<DriverDTO> addDriver(@Valid @RequestBody Driver driver, Principal principal) {
        driver.setCompanyName(getCompany(principal));
        return ResponseEntity.status(201).body(driverService.addDriver(driver));
    }

    // GET all — filtered by company
    @GetMapping
    public ResponseEntity<List<DriverDTO>> getAllDrivers(Principal principal) {
        return ResponseEntity.ok(driverService.getAllDriversByCompany(getCompany(principal)));
    }

    // GET by id
    @GetMapping("/{id}")
    public ResponseEntity<DriverDTO> getDriverById(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.getDriverById(id));
    }

    // UPDATE — preserve company
    @PutMapping("/{id}")
    public ResponseEntity<DriverDTO> updateDriver(@PathVariable Long id,
            @Valid @RequestBody Driver driver, Principal principal) {
        driver.setCompanyName(getCompany(principal));
        return ResponseEntity.ok(driverService.updateDriver(id, driver));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
        return ResponseEntity.ok("Driver deleted successfully");
    }

    // SEARCH by name — filtered
    @GetMapping("/search")
    public ResponseEntity<List<DriverDTO>> searchByName(@RequestParam String name, Principal principal) {
        return ResponseEntity.ok(driverService.searchByNameByCompany(name, getCompany(principal)));
    }

    // FILTER by availability — filtered
    @GetMapping("/filter/availability")
    public ResponseEntity<List<DriverDTO>> filterByAvailability(@RequestParam String status, Principal principal) {
        return ResponseEntity.ok(driverService.filterByAvailabilityByCompany(status, getCompany(principal)));
    }

    // SORT by experience — filtered
    @GetMapping("/sort/experience")
    public ResponseEntity<List<DriverDTO>> sortByExperience(@RequestParam String order, Principal principal) {
        return ResponseEntity.ok(driverService.sortByExperienceByCompany(order, getCompany(principal)));
    }
}