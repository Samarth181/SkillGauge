package com.skillgauge.controller;

import com.skillgauge.dto.Records.AdminStats;
import com.skillgauge.dto.Records.UserResponse;
import com.skillgauge.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// SecurityConfig already restricts /api/admin/** to ADMIN, so no role checks are needed here.
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.allUsers();
    }

    @GetMapping("/stats")
    public AdminStats stats() {
        return adminService.stats();
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
    }
}
