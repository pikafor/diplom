package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.TaskRequest;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.entity.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TaskService {

    List<TaskResponse> getUserTasks(User user);

    List<TaskResponse> getActiveTasks(User user);
    
    List<TaskResponse> getCompletedTasks(User user);
    
    List<TaskResponse> getOverdueTasks(User user);
    
    List<TaskResponse> getTasksByCategory(User user, String category);
    
    List<TaskResponse> getTasksDueToday(User user);
    
    List<TaskResponse> getTasksDueThisWeek(User user);
    
    List<TaskResponse> getHighPriorityTasks(User user);
    
    List<TaskResponse> getTasksWithTags(User user, String tag);
    
    Map<String, Object> getDetailedTaskStatistics(User user);
    
    Map<String, Integer> getTaskStatistics(User user);

    TaskResponse createTask(User user, TaskRequest request);

    TaskResponse completeTask(User user, Long taskId);
    
    TaskResponse updateTask(User user, Long taskId, TaskRequest request);

    void deleteTask(User user, Long taskId);
    
    void scheduleRecurringTasks(User user);
}