package com.studybud.controller.admin;

import com.studybud.dto.response.AdminDashboardResponse;
import com.studybud.service.AdminDashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(
            AdminDashboardService adminDashboardService
    ) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/dashboard/")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {

        AdminDashboardResponse dashboard =
                adminDashboardService.getDashboard();

        return ResponseEntity.ok(dashboard);
    }
}