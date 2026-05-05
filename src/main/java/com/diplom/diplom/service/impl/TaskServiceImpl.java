package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.TaskRequest;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.TaskGroup;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.mapper.TaskMapper;
import com.diplom.diplom.repository.TaskGroupRepository;
import com.diplom.diplom.repository.TaskRepository;
import com.diplom.diplom.service.AchievementService;
import com.diplom.diplom.service.GamificationService;
import com.diplom.diplom.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final GamificationService gamificationService;
    private final AchievementService achievementService;
    private final TaskGroupRepository taskGroupRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getUserTasks(User user) {
        return taskRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getActiveTasks(User user) {
        return taskRepository.findByUserAndCompletedOrderByPriority(user, false)
                .stream()
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getCompletedTasks(User user) {
        return taskRepository.findByUserAndCompletedOrderByCompletedAtDesc(user, true)
                .stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks(User user) {
        LocalDate now = LocalDate.now();
        return taskRepository.findByUserAndCompletedFalseAndDueDateBefore(user, now)
                .stream()
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByCategory(User user, String category) {
        try {
            Task.Category cat = Task.Category.valueOf(category.toUpperCase());
            return taskRepository.findByUserAndCategory(user, cat)
                    .stream()
                    .map(taskMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid category: " + category);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksDueToday(User user) {
        LocalDate today = LocalDate.now();
        return taskRepository.findByUserAndDueDateAndCompleted(user, today, false)
                .stream()
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksDueThisWeek(User user) {
        LocalDate today = LocalDate.now();
        LocalDate endOfWeek = today.plusWeeks(1);
        
        return taskRepository.findByUserAndDueDateBetweenAndCompleted(user, today, endOfWeek, false)
                .stream()
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getHighPriorityTasks(User user) {
        return taskRepository.findByUserAndCompletedOrderByPriority(user, false)
                .stream()
                .filter(task -> task.getPriority() == Task.Priority.HIGH || task.getPriority() == Task.Priority.CRITICAL)
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksWithTags(User user, String tag) {
        return taskRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .filter(task -> task.getTags() != null && 
                        task.getTags().stream().anyMatch(t -> t.equalsIgnoreCase(tag)))
                .map(task -> enrichTaskWithDueInfo(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDetailedTaskStatistics(User user) {
        List<Task> allTasks = taskRepository.findByUser(user);
        List<Task> completedTasks = allTasks.stream().filter(Task::getCompleted).collect(Collectors.toList());
        List<Task> activeTasks = allTasks.stream().filter(t -> !t.getCompleted()).collect(Collectors.toList());
        
        Map<String, Object> stats = new HashMap<>();
        
        // Основная статистика
        stats.put("total", allTasks.size());
        stats.put("completed", completedTasks.size());
        stats.put("active", activeTasks.size());
        stats.put("completionRate", allTasks.isEmpty() ? 0 : 
                Math.round((double) completedTasks.size() / allTasks.size() * 100));
        
        // Просроченные
        long overdue = allTasks.stream()
                .filter(t -> !t.getCompleted() && t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()))
                .count();
        stats.put("overdue", (int) overdue);
        
        // Сегодня
        long dueToday = allTasks.stream()
                .filter(t -> !t.getCompleted() && t.getDueDate() != null && t.getDueDate().isEqual(LocalDate.now()))
                .count();
        stats.put("dueToday", (int) dueToday);
        
        // Эта неделя
        LocalDate endOfWeek = LocalDate.now().plusWeeks(1);
        long dueThisWeek = allTasks.stream()
                .filter(t -> !t.getCompleted() && t.getDueDate() != null && 
                        (t.getDueDate().isEqual(LocalDate.now()) || t.getDueDate().isBefore(endOfWeek)))
                .count();
        stats.put("dueThisWeek", (int) dueThisWeek);
        
        // По категориям с деталями
        Map<String, Map<String, Object>> byCategory = allTasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory().getDisplayName() : "Другое",
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    Map<String, Object> catStats = new HashMap<>();
                                    catStats.put("total", list.size());
                                    catStats.put("completed", list.stream().filter(Task::getCompleted).count());
                                    catStats.put("xpEarned", list.stream()
                                            .filter(Task::getCompleted)
                                            .mapToInt(t -> t.getXpReward() != null ? t.getXpReward() : 0)
                                            .sum());
                                    return catStats;
                                }
                        )
                ));
        stats.put("byCategory", byCategory);
        
        // По приоритетам
        Map<String, Long> byPriority = allTasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getPriority().getDisplayName(),
                        Collectors.counting()));
        stats.put("byPriority", byPriority);
        
        // XP статистика
        int totalXp = completedTasks.stream()
                .mapToInt(t -> t.getXpReward() != null ? t.getXpReward() : 0)
                .sum();
        int avgXpPerTask = completedTasks.isEmpty() ? 0 : totalXp / completedTasks.size();
        stats.put("totalXpEarned", totalXp);
        stats.put("avgXpPerTask", avgXpPerTask);
        
        // Монеты
        int totalCoins = completedTasks.stream()
                .mapToInt(t -> t.getCoinReward() != null ? t.getCoinReward() : 0)
                .sum();
        stats.put("totalCoinsEarned", totalCoins);
        
        // Время (если отслеживается)
        Integer totalEstimated = allTasks.stream()
                .mapToInt(t -> t.getEstimatedMinutes() != null ? t.getEstimatedMinutes() : 0)
                .sum();
        Integer totalActual = completedTasks.stream()
                .mapToInt(t -> t.getActualMinutes() != null ? t.getActualMinutes() : 0)
                .sum();
        stats.put("estimatedTimeMinutes", totalEstimated);
        stats.put("actualTimeMinutes", totalActual);
        stats.put("timeEfficiency", totalEstimated > 0 ? 
                Math.round((double) totalActual / totalEstimated * 100) : 100);
        
        // Серия выполненных задач за день
        LocalDateTime dayAgo = LocalDateTime.now().minusDays(1);
        long tasksCompletedToday = completedTasks.stream()
                .filter(t -> t.getCompletedAt() != null && t.getCompletedAt().isAfter(dayAgo))
                .count();
        stats.put("completedToday", (int) tasksCompletedToday);
        
        // Лучший день (когда выполнено больше всего задач)
        Map<LocalDate, Long> tasksByDate = completedTasks.stream()
                .filter(t -> t.getCompletedAt() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getCompletedAt().toLocalDate(),
                        Collectors.counting()));
        
        LocalDate bestDay = tasksByDate.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        long bestDayCount = bestDay != null ? tasksByDate.get(bestDay) : 0;
        
        stats.put("bestDay", bestDay != null ? bestDay.toString() : "N/A");
        stats.put("bestDayCount", (int) bestDayCount);
        
        // Текущая серия дней с выполненными задачами
        long currentStreak = calculateCurrentStreak(completedTasks);
        stats.put("currentStreak", currentStreak);
        
        return stats;
    }
    
    private long calculateCurrentStreak(List<Task> completedTasks) {
        if (completedTasks.isEmpty()) return 0;
        
        LocalDate today = LocalDate.now();
        long streak = 0;
        LocalDate checkDate = today;
        
        while (true) {
            final LocalDate currentCheckDate = checkDate; // Делаем effectively final для lambda
            boolean hasCompletionOnDate = completedTasks.stream()
                    .anyMatch(t -> t.getCompletedAt() != null && 
                            t.getCompletedAt().toLocalDate().isEqual(currentCheckDate));
            
            if (!hasCompletionOnDate) {
                // Проверяем, не начали ли мы только что (сегодня еще могли не выполнить)
                if (checkDate.equals(today)) {
                    checkDate = checkDate.minusDays(1);
                    continue;
                }
                break;
            }
            
            streak++;
            checkDate = checkDate.minusDays(1);
            
            // Ограничиваем максимальную серию
            if (streak > 365) break;
        }
        
        return streak;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getTaskStatistics(User user) {
        List<Task> allTasks = taskRepository.findByUser(user);
        
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", allTasks.size());
        stats.put("completed", allTasks.stream().filter(Task::getCompleted).collect(Collectors.toList()).size());
        stats.put("active", allTasks.stream().filter(t -> !t.getCompleted()).collect(Collectors.toList()).size());
        stats.put("overdue", (int) allTasks.stream()
                .filter(t -> !t.getCompleted() && t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()))
                .count());
        
        // По категориям
        stats.put("work", (int) allTasks.stream().filter(t -> t.getCategory() == Task.Category.WORK).count());
        stats.put("study", (int) allTasks.stream().filter(t -> t.getCategory() == Task.Category.STUDY).count());
        stats.put("health", (int) allTasks.stream().filter(t -> t.getCategory() == Task.Category.HEALTH).count());
        stats.put("fitness", (int) allTasks.stream().filter(t -> t.getCategory() == Task.Category.FITNESS).count());
        
        // По приоритетам
        stats.put("critical", (int) allTasks.stream().filter(t -> t.getPriority() == Task.Priority.CRITICAL).count());
        stats.put("high", (int) allTasks.stream().filter(t -> t.getPriority() == Task.Priority.HIGH).count());
        stats.put("medium", (int) allTasks.stream().filter(t -> t.getPriority() == Task.Priority.MEDIUM).count());
        
        return stats;
    }

    @Override
    @Transactional
    public TaskResponse createTask(User user, TaskRequest request) {
        log.info("=== CREATE TASK REQUEST ===");
        log.info("Title: {}", request.getTitle());
        log.info("GroupId: {}", request.getGroupId());
        log.info("Priority: {}", request.getPriority());
        log.info("===========================");
        
        Task task = taskMapper.toEntity(request);
        task.setUser(user);
        
        // Устанавливаем группу если указана
        if (request.getGroupId() != null) {
            log.info("Attempting to set group with ID: {}", request.getGroupId());
            TaskGroup group = taskGroupRepository.findById(request.getGroupId())
                    .orElseThrow(() -> new RuntimeException("Group not found with id: " + request.getGroupId()));
            
            if (!group.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Group does not belong to user");
            }
            
            task.setGroup(group);
            log.info("Group set successfully: {}", group.getName());
        } else {
            log.info("No group specified for task");
        }
        
        // Гарантируем, что xpReward установлен на основе приоритета
        if (task.getXpReward() == null && task.getPriority() != null) {
            task.setXpReward(task.getPriority().getXpReward());
        }
        
        // Автоматический расчет награды монетами если не указана
        if (request.getCoinReward() == null || request.getCoinReward() == 0) {
            int baseCoinReward = (task.getXpReward() != null ? task.getXpReward() : 25) / 5; // 1 монета за 5 XP
            task.setCoinReward(baseCoinReward);
        }

        Task savedTask = taskRepository.save(task);
        log.info("=== TASK SAVED ===");
        log.info("Task ID: {}", savedTask.getId());
        log.info("Title: {}", savedTask.getTitle());
        log.info("Group ID: {}", savedTask.getGroup() != null ? savedTask.getGroup().getId() : "NULL");
        log.info("Group Name: {}", savedTask.getGroup() != null ? savedTask.getGroup().getName() : "NULL");
        log.info("==================");
        
        return enrichTaskWithDueInfo(taskMapper.toResponse(savedTask));
    }
    
    @Override
    @Transactional
    public TaskResponse updateTask(User user, Long taskId, TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Task does not belong to user");
        }

        // Обновляем поля
        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getPriority() != null) {
            task.setPriority(Task.Priority.valueOf(request.getPriority()));
            task.setXpReward(task.getPriority().getXpReward());
        }
        if (request.getCategory() != null) task.setCategory(Task.Category.valueOf(request.getCategory()));
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getCoinReward() != null) task.setCoinReward(request.getCoinReward());
        if (request.getEstimatedMinutes() != null) task.setEstimatedMinutes(request.getEstimatedMinutes());
        if (request.getTags() != null) task.setTags(request.getTags());
        if (request.getGroupId() != null) {
            log.info("Updating task group. New GroupId: {}", request.getGroupId());
            if (request.getGroupId() == 0) {
                // Если передан 0, убираем группу
                task.setGroup(null);
                log.info("Group removed from task");
            } else {
                TaskGroup group = taskGroupRepository.findById(request.getGroupId())
                        .orElseThrow(() -> new RuntimeException("Group not found with id: " + request.getGroupId()));
                
                if (!group.getUser().getId().equals(user.getId())) {
                    throw new RuntimeException("Group does not belong to user");
                }
                
                task.setGroup(group);
                log.info("Group updated to: {}", group.getName());
            }
        }

        Task updatedTask = taskRepository.save(task);
        log.info("User {} updated task: {}", user.getUsername(), taskId);

        return enrichTaskWithDueInfo(taskMapper.toResponse(updatedTask));
    }

    @Override
    @Transactional
    public TaskResponse completeTask(User user, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Task does not belong to user");
        }

        if (task.getCompleted()) {
            throw new RuntimeException("Task already completed");
        }

        task.setCompleted(true);
        task.setCompletedAt(LocalDateTime.now());
        
        // Бонус за выполнение в срок
        int bonusXp = 0;
        int baseXp = task.getXpReward() != null ? task.getXpReward() : task.getPriority().getXpReward();
        
        if (task.getDueDate() != null && !task.getDueDate().isBefore(LocalDate.now())) {
            bonusXp = (int)(baseXp * 0.2); // 20% бонуса
        }
        
        int totalXp = baseXp + bonusXp;
        
        Task completedTask = taskRepository.save(task);

        // Начисляем XP и монеты
        gamificationService.addXp(user, totalXp, "TASK_COMPLETION");
        if (task.getCoinReward() > 0) {
            gamificationService.addCoins(user, task.getCoinReward(), "TASK_COMPLETION");
        }
        
        achievementService.checkAndUnlockAchievements(user);

        log.info("User {} completed task: {} (+{} XP, +{} coins)", 
                user.getUsername(), task.getTitle(), totalXp, task.getCoinReward());

        TaskResponse response = taskMapper.toResponse(completedTask);
        if (bonusXp > 0) {
            response.setXpReward(totalXp); // Возвращаем с учетом бонуса
        }
        
        return response;
    }

    @Override
    @Transactional
    public void deleteTask(User user, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Task does not belong to user");
        }

        taskRepository.delete(task);
        log.info("User {} deleted task: {}", user.getUsername(), task.getTitle());
    }
    
    @Override
    @Transactional
    public void scheduleRecurringTasks(User user) {
        List<Task> recurringTasks = taskRepository.findByUserAndIsRecurring(user, true);
        LocalDate today = LocalDate.now();
        
        for (Task task : recurringTasks) {
            if (task.getRecurrenceType() == null) continue;
            
            LocalDateTime lastCompletion = task.getCompletedAt();
            if (lastCompletion == null) continue;
            
            boolean shouldCreate = false;
            
            switch (task.getRecurrenceType()) {
                case DAILY:
                    shouldCreate = lastCompletion.isBefore(LocalDateTime.now().minusDays(1));
                    break;
                case WEEKLY:
                    shouldCreate = lastCompletion.isBefore(LocalDateTime.now().minusWeeks(1));
                    break;
                case MONTHLY:
                    shouldCreate = lastCompletion.isBefore(LocalDateTime.now().minusMonths(1));
                    break;
                case CUSTOM:
                    int days = task.getRecurrenceValue() != null ? task.getRecurrenceValue() : 7;
                    shouldCreate = lastCompletion.isBefore(LocalDateTime.now().minusDays(days));
                    break;
            }
            
            if (shouldCreate) {
                // Создаем новую задачу
                Task newTask = new Task();
                newTask.setTitle(task.getTitle());
                newTask.setDescription(task.getDescription());
                newTask.setPriority(task.getPriority());
                newTask.setCategory(task.getCategory());
                newTask.setDueDate(today.plusDays(1)); // Дедлайн завтра
                newTask.setXpReward(task.getXpReward());
                newTask.setCoinReward(task.getCoinReward());
                newTask.setEstimatedMinutes(task.getEstimatedMinutes());
                newTask.setTags(task.getTags());
                newTask.setUser(user);
                newTask.setParentTaskId(task.getId());
                newTask.setIsRecurring(true);
                newTask.setGroup(task.getGroup()); // Сохраняем группу
                
                taskRepository.save(newTask);
                log.info("Created recurring task for user {}: {}", user.getUsername(), newTask.getTitle());
            }
        }
    }
    
    /**
     * Добавляет информацию о дедлайне в ответ
     */
    private TaskResponse enrichTaskWithDueInfo(TaskResponse response) {
        if (response.getDueDate() != null && !response.getCompleted()) {
            LocalDate today = LocalDate.now();
            long daysUntil = ChronoUnit.DAYS.between(today, response.getDueDate());
            response.setDaysUntilDue((int) daysUntil);
            response.setIsOverdue(daysUntil < 0);
        }
        return response;
    }
}