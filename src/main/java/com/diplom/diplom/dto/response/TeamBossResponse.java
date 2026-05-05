package com.diplom.diplom.dto.response;

import com.diplom.diplom.entity.TeamBoss;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TeamBossResponse {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private Integer currentHealth;
    private Integer maxHealth;
    private Integer level;
    private TeamBoss.Status status;
    private Integer stage;
    private Integer totalStages;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
    private AchievementResponse reward;
    private Long participantsCount;
    private Long totalDamage;
    private TeamBossResponse nextBoss;
}