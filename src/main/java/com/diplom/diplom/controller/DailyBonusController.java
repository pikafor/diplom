package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.DailyBonusResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.DailyBonusService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bonus")
@RequiredArgsConstructor
public class DailyBonusController {

    private final DailyBonusService bonusService;
    private final UserService userService;

    @GetMapping("/status")
    public ResponseEntity<DailyBonusResponse> getBonusStatus(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        DailyBonusResponse response = bonusService.getBonusStatus(user);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/claim")
    public ResponseEntity<DailyBonusResponse> claimDailyBonus(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        DailyBonusResponse response = bonusService.claimDailyBonus(user);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<DailyBonusResponse>> getAllBonuses() {
        
        List<DailyBonusResponse> responses = bonusService.getAllBonuses();
        
        return ResponseEntity.ok(responses);
    }
}