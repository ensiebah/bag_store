package com.secondhand.bag_store.user.controller;

import com.secondhand.bag_store.user.dto.DashboardStatsResponse;
import com.secondhand.bag_store.user.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsResponse> dashboard() {

        return ResponseEntity.ok(
                dashboardService.getStats()
        );
    }
}