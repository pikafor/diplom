package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private String priority;
    private String priorityColor;
    private String category;
    private String categoryIcon;
    private LocalDate dueDate;
    private Boolean completed;
    private Integer xpReward;
    private Integer coinReward;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private Integer estimatedMinutes;
    private Integer actualMinutes;
    private List<String> tags;
    private Boolean isRecurring;
    private Long parentTaskId;
    private Integer daysUntilDue;
    private Boolean isOverdue;
    private Long groupId;
    private String groupName;
    private String groupColor;
}
