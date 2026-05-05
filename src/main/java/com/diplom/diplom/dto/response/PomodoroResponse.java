package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PomodoroResponse {
    private Long id;
    private String taskTitle;
    private Integer durationMinutes;
    private Integer breaksCount;
    private Boolean completed;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Integer earnedXp;
    private Integer earnedCoins;
}