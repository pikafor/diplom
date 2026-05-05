package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ReportResponse {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String reportType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer activeTasksCount;
    private Integer xpGained;
    private Integer coinsGained;
    private Integer streakDays;
    private Double productivityScore;
    private String aiInsights;
    private LocalDateTime generatedAt;
    
    // Дополнительная статистика по приоритетам
    private Integer criticalTasksCount;
    private Integer highPriorityTasksCount;
    private Integer mediumPriorityTasksCount;
    private Integer lowPriorityTasksCount;
    
    // Информация о задачах
    private List<TaskInfoDTO> completedTasksList;
    private List<TaskInfoDTO> activeTasksList;
    
    @Data
    @Builder
    public static class TaskInfoDTO {
        private String title;
        private String description;
        private String priority;
        private String priorityDisplayName;
        private String category;
        private String groupName;
        private Integer xpReward;
        private LocalDateTime completedAt;
    }
}
