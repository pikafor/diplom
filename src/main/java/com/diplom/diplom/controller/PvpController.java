package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.PvpCompetitionResponse;
import com.diplom.diplom.dto.response.PvpLeaderboardResponse;
import com.diplom.diplom.dto.response.PvpRankResponse;
import com.diplom.diplom.entity.PvpCompetition;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.service.PvpService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pvp")
@RequiredArgsConstructor
public class PvpController {

    private final PvpService pvpService;
    private final UserService userService;

    @PostMapping("/competitions")
    public ResponseEntity<PvpCompetitionResponse> createCompetition(
            @RequestParam PvpCompetition.CompetitionType type,
            @RequestParam PvpCompetition.Period period) {
        
        var response = pvpService.createCompetition(type, period);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/competitions/{competitionId}")
    public ResponseEntity<PvpCompetitionResponse> getCompetitionDetails(
            @PathVariable Long competitionId) {
        
        var response = pvpService.getCompetitionDetails(competitionId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/competitions/current")
    public ResponseEntity<List<PvpCompetitionResponse>> getCurrentCompetitions() {
        
        var responses = pvpService.getCurrentCompetitions();
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/competitions/upcoming")
    public ResponseEntity<List<PvpCompetitionResponse>> getUpcomingCompetitions(
            @RequestParam LocalDateTime date) {
        
        var responses = pvpService.getUpcomingCompetitions(date);
        
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/competitions/{competitionId}/join")
    public ResponseEntity<PvpCompetitionResponse> joinCompetition(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long competitionId) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = pvpService.joinCompetition(user, competitionId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rank")
    public ResponseEntity<PvpRankResponse> getUserRank(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long competitionId) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = pvpService.getUserRank(user, competitionId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<PvpLeaderboardResponse> getLeaderboard(
            @RequestParam Long competitionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        var response = pvpService.getLeaderboard(competitionId, page, size);
        
        return ResponseEntity.ok(response);
    }
}