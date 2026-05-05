package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.TaskRequest;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.TaskService;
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
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getUserTasks(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskService.getUserTasks(user));
    }

    @GetMapping("/active")
    public ResponseEntity<List<TaskResponse>> getActiveTasks(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskService.getActiveTasks(user));
    }
    
    @GetMapping("/high-priority")
    public ResponseEntity<List<TaskResponse>> getHighPriorityTasks(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskService.getHighPriorityTasks(user));
    }
    
    @GetMapping("/tags/{tag}")
    public ResponseEntity<List<TaskResponse>> getTasksByTag(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String tag) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskService.getTasksWithTags(user, tag));
    }
    
    @GetMapping("/statistics/detailed")
    public ResponseEntity<Map<String, Object>> getDetailedStatistics(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskService.getDetailedTaskStatistics(user));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TaskRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskService.createTask(user, request));
    }

    @PutMapping("/{taskId}/complete")
    public ResponseEntity<Map<String, Object>> completeTask(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long taskId) {
        User user = userService.findByUsername(userDetails.getUsername());
        TaskResponse completedTask = taskService.completeTask(user, taskId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Task completed successfully");
        response.put("xpEarned", completedTask.getXpReward());
        response.put("task", completedTask);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> deleteTask(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long taskId) {
        User user = userService.findByUsername(userDetails.getUsername());
        taskService.deleteTask(user, taskId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Task deleted successfully");

        return ResponseEntity.ok(response);
    }
}