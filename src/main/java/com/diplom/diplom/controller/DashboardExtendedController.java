package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.DashboardExtendedResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.DashboardService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardExtendedController {

    private final DashboardService dashboardService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<DashboardExtendedResponse> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(dashboardService.getDashboardData(user));
    }
}