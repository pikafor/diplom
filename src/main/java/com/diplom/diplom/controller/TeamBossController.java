package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.TeamBossResponse;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.service.TeamBossService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/team-bosses")
@RequiredArgsConstructor
public class TeamBossController {

    private final TeamBossService teamBossService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<TeamBossResponse> createTeamBoss(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String iconUrl,
            @RequestParam int maxHealth,
            @RequestParam(defaultValue = "1") int level,
            @RequestParam(defaultValue = "1") int stage,
            @RequestParam(defaultValue = "1") int totalStages) {
        
        var response = teamBossService.createTeamBoss(name, description, iconUrl, maxHealth, level, stage, totalStages);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current")
    public ResponseEntity<TeamBossResponse> getActiveBoss() {
        
        var response = teamBossService.getActiveBoss();
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bossId}/attack")
    public ResponseEntity<TeamBossResponse> attackBoss(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long bossId,
            @RequestParam int damage) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = teamBossService.attackBoss(user, damage);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bossId}/complete")
    public ResponseEntity<TeamBossResponse> completeBoss(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long bossId) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = teamBossService.completeBoss(user);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{bossId}")
    public ResponseEntity<TeamBossResponse> getBossStatus(
            @PathVariable Long bossId) {
        
        var response = teamBossService.getBossStatus(bossId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/next-stage")
    public ResponseEntity<TeamBossResponse> getNextBossStage() {
        
        var response = teamBossService.getNextBossStage();
        
        return ResponseEntity.ok(response);
    }
}