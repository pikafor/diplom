package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class HabitResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String categoryIcon;
    private String frequency;
    private Integer targetCount;
    private Integer currentStreak;
    private Integer bestStreak;
    private String difficulty;
    private String difficultyColor;
    private Integer rewardXp;
    private Integer rewardCoins;
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime reminderTime;
    private List<Integer> customDays;
    private List<String> tags;
    private LocalDateTime lastCompletedAt;
    private Integer totalCompletions;
    private Integer failedCount;
    private LocalDateTime createdAt;
    // Поля для отслеживания прогресса
    private Integer todayCount = 0;
    private Boolean isCompletedToday = false;
    private Double completionRate = 0.0; // Процент выполнения
    private Integer daysUntilDue; // Дней до конца челленджа
}
