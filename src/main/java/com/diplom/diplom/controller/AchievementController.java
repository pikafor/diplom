package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.AchievementResponse;
import com.diplom.diplom.dto.response.ActivityFeedResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.AchievementService;
import com.diplom.diplom.service.SocialFeedService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achievements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AchievementController {

    private final AchievementService achievementService;
    private final UserService userService;
    private final SocialFeedService socialFeedService;

    @GetMapping
    public ResponseEntity<List<AchievementResponse>> getAllAchievements(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(achievementService.getAllAchievements(user));
    }

    @GetMapping("/my")
    public ResponseEntity<List<AchievementResponse>> getUserAchievements(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(achievementService.getUserAchievements(user));
    }

    @PostMapping("/{achievementId}/share")
    public ResponseEntity<ActivityFeedResponse> shareAchievement(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long achievementId) {
        User user = userService.findByUsername(userDetails.getUsername());
        var response = socialFeedService.shareAchievement(user, achievementId);
        return ResponseEntity.ok(response);
    }
}