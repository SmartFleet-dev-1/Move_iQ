package com.edutech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.VehicleDTO;
import com.edutech.entity.Vehicle;
import com.edutech.service.UserService;
import com.edutech.service.VehicleService;

import javax.validation.Valid;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin("*")
public class VehicleController {

    @Autowired
    private VehicleService service;

    @Autowired
    private UserService userService; // 🆕

    // 🆕 Helper — get company name from logged-in user
    private String getCompany(Principal principal) {
        return userService.getCompanyForUser(principal.getName());
    }

    // POST — auto-tag with company
    @PostMapping
    public ResponseEntity<VehicleDTO> add(@Valid @RequestBody Vehicle v, Principal principal) {
        v.setCompanyName(getCompany(principal)); // 🆕
        return ResponseEntity.status(201).body(service.addVehicle(v));
    }

    // GET all — filtered by company
    @GetMapping
    public ResponseEntity<List<VehicleDTO>> getAll(Principal principal) {
        return ResponseEntity.ok(service.getAllVehiclesByCompany(getCompany(principal))); // 🆕
    }

    // GET by id
    @GetMapping("/{id}")
    public ResponseEntity<VehicleDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getVehicleById(id));
    }

    // UPDATE — preserve company
    @PutMapping("/{id}")
    public ResponseEntity<VehicleDTO> update(@PathVariable Long id,
            @Valid @RequestBody Vehicle v, Principal principal) {
        v.setCompanyName(getCompany(principal)); // 🆕
        return ResponseEntity.ok(service.updateVehicle(id, v));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.deleteVehicle(id);
        return ResponseEntity.ok("Vehicle deleted");
    }

    // SEARCH by number — filtered
    @GetMapping("/search/number")
    public ResponseEntity<VehicleDTO> searchByNumber(@RequestParam String vehicleNumber, Principal principal) {
        return ResponseEntity.ok(service.searchByVehicleNumberByCompany(vehicleNumber, getCompany(principal))); // 🆕
    }

    // SEARCH by brand — filtered
    @GetMapping("/search/brand")
    public ResponseEntity<List<VehicleDTO>> searchByBrand(@RequestParam String brand, Principal principal) {
        return ResponseEntity.ok(service.searchByBrandByCompany(brand, getCompany(principal))); // 🆕
    }

    // FILTER by status — filtered
    @GetMapping("/filter/status")
    public ResponseEntity<List<VehicleDTO>> filterByStatus(@RequestParam String status, Principal principal) {
        return ResponseEntity.ok(service.filterByStatusByCompany(status, getCompany(principal))); // 🆕
    }

    // SORT by year — filtered
    @GetMapping("/sort/year")
    public ResponseEntity<List<VehicleDTO>> sortByYear(@RequestParam String order, Principal principal) {
        return ResponseEntity.ok(service.sortByYearByCompany(order, getCompany(principal))); // 🆕
    }

    // SORT by mileage — filtered
    @GetMapping("/sort/mileage")
    public ResponseEntity<List<VehicleDTO>> sortByMileage(@RequestParam String order, Principal principal) {
        return ResponseEntity.ok(service.sortByMileageByCompany(order, getCompany(principal))); // 🆕
    }

    // ASSIGN DRIVER
    @PutMapping("/{vehicleId}/assign-driver/{driverId}")
    public ResponseEntity<VehicleDTO> assignDriver(@PathVariable Long vehicleId,
            @PathVariable Long driverId) {
        return ResponseEntity.ok(service.assignDriver(vehicleId, driverId));
    }
}