package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.StartPomodoroRequest;
import com.diplom.diplom.dto.response.PomodoroResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.PomodoroService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pomodoro")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PomodoroController {

    private final PomodoroService pomodoroService;
    private final UserService userService;

    @PostMapping("/start")
    public ResponseEntity<PomodoroResponse> startSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody StartPomodoroRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(pomodoroService.startSession(user, request));
    }

    @PostMapping("/complete")
    public ResponseEntity<Map<String, Object>> completeSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {
        User user = userService.findByUsername(userDetails.getUsername());

        // Создаем сессию и сразу завершаем
        StartPomodoroRequest startRequest = new StartPomodoroRequest();
        if (request.get("taskId") != null && !request.get("taskId").toString().isEmpty()) {
            startRequest.setTaskId(Long.parseLong(request.get("taskId").toString()));
        }
        startRequest.setDurationMinutes(25);

        PomodoroResponse session = pomodoroService.startSession(user, startRequest);
        PomodoroResponse completed = pomodoroService.completeSession(user, session.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("earnedXp", completed.getEarnedXp());
        response.put("earnedCoins", completed.getEarnedCoins());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<PomodoroResponse>> getHistory(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(pomodoroService.getUserSessions(user));
    }
}