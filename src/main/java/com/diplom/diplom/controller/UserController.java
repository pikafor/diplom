package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.UserProfileResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        userService.updateLastActive(user);
        UserProfileResponse profile = userService.getUserProfile(user);
        
        log.info("=== CONTROLLER RESPONSE ===");
        log.info("Username: {}", profile.getUsername());
        log.info("Completed: {}", profile.getCompletedTasksCount());
        log.info("Active: {}", profile.getActiveTasksCount());
        log.info("Total XP: {}", profile.getTotalXp());
        log.info("Achievements: {}", profile.getAchievementsCount());
        log.info("Streak: {}", profile.getStreakDays());
        log.info("===========================");
        
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/stats")
    public ResponseEntity<UserProfileResponse> getStats(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(userService.getUserProfile(user));
    }
}