package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class UserProfileResponse {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Integer level;
    private Integer xp;
    private Integer totalXp;
    private Integer nextLevelXp;
    private Integer xpProgressPercent;
    private Integer completedTasksCount;
    private Integer activeTasksCount;
    private Integer achievementsCount;
    private Integer streakDays;
    private List<TaskResponse> recentTasks;
    private List<AchievementResponse> achievements;
}