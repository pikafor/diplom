package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_feed")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityFeed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private ActivityType activityType;

    private Long entityId;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    private Boolean isPublic = true;

    private LocalDateTime createdAt;

    public enum ActivityType {
        COMPLETED_TASK,
        LEVEL_UP,
        UNLOCKED_ACHIEVEMENT,
        EARNED_XP,
        EARNED_COINS,
        EARNED_GEMS,
        STREAK_MILESTONE,
        STREAK_BROKEN,
        AVATAR_LEVEL_UP,
        PET_SAD,
        COMPLETED_CHALLENGE,
        STARTED_POMODORO,
        COMPLETED_HABIT
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}