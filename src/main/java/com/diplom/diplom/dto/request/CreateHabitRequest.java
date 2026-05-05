package com.diplom.diplom.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateHabitRequest {
    private String title;
    private String description;
    private String category; // HEALTH, FITNESS, STUDY, etc.
    private String frequency; // DAILY, WEEKLY, MONTHLY, CUSTOM
    private Integer targetCount;
    private String difficulty; // EASY, MEDIUM, HARD, EXTREME
    private Integer rewardXp;
    private Integer rewardCoins;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime reminderTime;
    private List<Integer> customDays; // [1, 3, 5] for Mon, Wed, Fri
    private List<String> tags;
}
