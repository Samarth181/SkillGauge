package com.skillgauge.service;

import com.skillgauge.dto.Records.AdminStats;
import com.skillgauge.dto.Records.UserResponse;
import com.skillgauge.exception.ApiException;
import com.skillgauge.model.User;
import com.skillgauge.repository.AnalysisRepository;
import com.skillgauge.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository users;
    private final AnalysisRepository analyses;

    public AdminService(UserRepository users, AnalysisRepository analyses) {
        this.users = users;
        this.analyses = analyses;
    }

    public List<UserResponse> allUsers() {
        return users.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getUsername(), u.getRole(), u.getCreatedAt()))
                .toList();
    }

    public AdminStats stats() {
        return new AdminStats(users.count(), analyses.count());
    }

    // ADMINS are protected so the app always keeps an admin account.
    // Deleting a USER also deletes their analyses (ON DELETE CASCADE in schema.sql).
    @Transactional
    public void deleteUser(Long id) {
        User user = users.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if ("ADMIN".equals(user.getRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin accounts cannot be deleted");
        }
        users.delete(user);
    }
}
