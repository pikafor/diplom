package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.CompleteHabitRequest;
import com.diplom.diplom.dto.request.CreateHabitRequest;
import com.diplom.diplom.dto.response.HabitResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.HabitService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/habits")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HabitController {

    private final HabitService habitService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<HabitResponse>> getUserHabits(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(habitService.getUserHabits(user));
    }

    @PostMapping
    public ResponseEntity<HabitResponse> createHabit(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateHabitRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(habitService.createHabit(user, request));
    }

    @PostMapping("/complete")
    public ResponseEntity<Map<String, Object>> completeHabit(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CompleteHabitRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        habitService.completeHabit(user, request.getHabitId(), request.getCount());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Habit completed successfully");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{habitId}")
    public ResponseEntity<Map<String, Object>> deleteHabit(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long habitId) {
        User user = userService.findByUsername(userDetails.getUsername());
        habitService.deleteHabit(user, habitId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Habit deleted successfully");

        return ResponseEntity.ok(response);
    }
}