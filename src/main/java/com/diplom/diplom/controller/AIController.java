package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.AITaskRequest;
import com.diplom.diplom.dto.request.TaskRequest;
import com.diplom.diplom.dto.response.AIResponse;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.GigaChatService;
import com.diplom.diplom.service.TaskService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AIController {

    private final GigaChatService gigaChatService;
    private final TaskService taskService;
    private final UserService userService;

    /**
     * Генерирует расписание задач на основе продуктивности пользователя
     */
    @PostMapping("/schedule")
    public ResponseEntity<AIResponse> generateTaskSchedule(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AITaskRequest request) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        List<TaskResponse> taskResponses = taskService.getUserTasks(user);
        
        // Преобразуем TaskResponse в Task для передачи в GigaChatService
        // Так как у нас нет полного доступа к сущности Task, создадим минимальную версию
        List<Task> userTasks = taskResponses.stream().map(tr -> {
            Task task = new Task();
            task.setTitle(tr.getTitle());
            task.setDescription(tr.getDescription());
            task.setPriority(com.diplom.diplom.entity.Task.Priority.valueOf(tr.getPriority()));
            task.setCategory(com.diplom.diplom.entity.Task.Category.valueOf(tr.getCategory()));
            task.setXpReward(tr.getXpReward());
            task.setCompleted(tr.getCompleted());
            return task;
        }).collect(java.util.stream.Collectors.toList());
        
        String schedule = gigaChatService.generateTaskSchedule(user, userTasks, request.getDateRange());
        
        return ResponseEntity.ok(AIResponse.builder()
                .success(true)
                .data(schedule)
                .build());
    }

    /**
     * Прогнозирует риск выгорания пользователя
     */
    @GetMapping("/burnout-risk")
    public ResponseEntity<AIResponse> predictBurnoutRisk(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        String riskAnalysis = gigaChatService.predictBurnoutRisk(user);
        
        return ResponseEntity.ok(AIResponse.builder()
                .success(true)
                .data(riskAnalysis)
                .build());
    }

    /**
     * Разбивает задачу на подзадачи
     */
    @PostMapping("/split-task")
    public ResponseEntity<AIResponse> splitTaskIntoSubtasks(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AITaskRequest request) {
        
        String subtasks = gigaChatService.splitTaskIntoSubtasks(
                request.getTaskTitle(), 
                request.getTaskDescription(), 
                request.getComplexity());
        
        return ResponseEntity.ok(AIResponse.builder()
                .success(true)
                .data(subtasks)
                .build());
    }

    /**
     * Обрабатывает голосовую команду и создает задачу
     */
    @PostMapping("/voice-command")
    public ResponseEntity<AIResponse> processVoiceCommand(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AITaskRequest request) {
        
        String taskJson = gigaChatService.processVoiceCommand(request.getVoiceCommand());
        
        return ResponseEntity.ok(AIResponse.builder()
                .success(true)
                .data(taskJson)
                .build());
    }
}