package com.edutech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.InsuranceDTO;
import com.edutech.entity.Insurance;
import com.edutech.service.InsuranceService;
import com.edutech.service.UserService;
import com.edutech.service.VehicleService;

import javax.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/insurance")
@CrossOrigin("*")
public class InsuranceController {

    @Autowired
    private InsuranceService service;

    @Autowired
    private UserService userService; // 🆕

    @Autowired
    private VehicleService vehicleService; // 🆕

    // 🆕 Helper
    private Set<Long> getCompanyVehicleIds(Principal principal) {
        String companyName = userService.getCompanyForUser(principal.getName());
        return vehicleService.getVehicleIdsByCompany(companyName);
    }

    // POST
    @PostMapping
    public ResponseEntity<InsuranceDTO> addInsurance(
            @RequestParam Long vehicleId,
            @Valid @RequestBody Insurance insurance) {
        return ResponseEntity.status(201).body(service.addInsurance(insurance, vehicleId));
    }

    // GET all — filtered by company
    @GetMapping
    public ResponseEntity<List<InsuranceDTO>> getAllInsurance(Principal principal) {
        return ResponseEntity.ok(service.getAllInsuranceByCompany(getCompanyVehicleIds(principal))); // 🆕
    }

    // GET by id
    @GetMapping("/{id}")
    public ResponseEntity<InsuranceDTO> getInsuranceById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getInsuranceById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<InsuranceDTO> updateInsurance(
            @PathVariable Long id,
            @RequestParam Long vehicleId,
            @Valid @RequestBody Insurance insurance) {
        return ResponseEntity.ok(service.updateInsurance(id, insurance, vehicleId));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteInsurance(@PathVariable Long id) {
        service.deleteInsurance(id);
        return ResponseEntity.ok("Insurance deleted successfully");
    }

    // SEARCH by provider — filtered
    @GetMapping("/search")
    public ResponseEntity<List<InsuranceDTO>> searchByProviderName(
            @RequestParam String providerName, Principal principal) {
        return ResponseEntity.ok(service.searchByProviderByCompany(providerName, getCompanyVehicleIds(principal))); // 🆕
    }

    // FILTER by coverage — filtered
    @GetMapping("/filter/coverage")
    public ResponseEntity<List<InsuranceDTO>> filterByCoverageType(
            @RequestParam String coverageType, Principal principal) {
        return ResponseEntity.ok(service.filterByCoverageByCompany(coverageType, getCompanyVehicleIds(principal))); // 🆕
    }

    // SORT by premium — filtered
    @GetMapping("/sort/premium")
    public ResponseEntity<List<InsuranceDTO>> sortByPremium(
            @RequestParam String order, Principal principal) {
        return ResponseEntity.ok(service.sortByPremiumByCompany(order, getCompanyVehicleIds(principal))); // 🆕
    }
}