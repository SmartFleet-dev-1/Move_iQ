package com.edutech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.DriverDashboardDTO;
import com.edutech.service.DriverPortalService;

@RestController
@RequestMapping("/api/driver")
public class DriverPortalController {

    @Autowired
    private DriverPortalService driverPortalService;

    /**
     * GET /api/driver/my-dashboard
     * Returns all dashboard data for the logged-in driver.
     */
    @GetMapping("/my-dashboard")
    public ResponseEntity<DriverDashboardDTO> getMyDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }

        DriverDashboardDTO dashboard = driverPortalService
                .getDashboardData(userDetails.getUsername());

        return ResponseEntity.ok(dashboard);
    }
}