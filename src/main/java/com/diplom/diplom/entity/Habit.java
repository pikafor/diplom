package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habits")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    private Category category = Category.HEALTH;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private Frequency frequency = Frequency.DAILY;

    @Column(name = "target_count")
    private Integer targetCount = 1;

    @Column(name = "current_streak", nullable = false)
    private Integer currentStreak = 0;

    @Column(name = "best_streak", nullable = false)
    private Integer bestStreak = 0;

    @Column(name = "completed_dates", columnDefinition = "TEXT")
    private String completedDates;

    @Column(name = "reward_xp")
    private Integer rewardXp = 10;

    @Column(name = "reward_coins")
    private Integer rewardCoins = 5;

    @Column(name = "difficulty")
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty = Difficulty.MEDIUM;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "reminder_time")
    private LocalTime reminderTime;

    @Column(name = "custom_days")
    private List<Integer> customDays; // Для CUSTOM частоты: [1, 3, 5] - Пн, Ср, Пт

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "habit_tags", joinColumns = @JoinColumn(name = "habit_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @Column(name = "last_completed_at")
    private LocalDateTime lastCompletedAt;

    @Column(name = "total_completions")
    private Integer totalCompletions = 0;

    @Column(name = "failed_count")
    private Integer failedCount = 0;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Frequency {
        DAILY, WEEKLY, MONTHLY, CUSTOM
    }

    public enum Category {
        HEALTH("Здоровье", "fas fa-heartbeat"),
        FITNESS("Спорт", "fas fa-dumbbell"),
        STUDY("Учеба", "fas fa-book"),
        WORK("Работа", "fas fa-briefcase"),
        MEDITATION("Медитация", "fas fa-spa"),
        READING("Чтение", "fas fa-book-open"),
        WATER("Вода", "fas fa-tint"),
        SLEEP("Сон", "fas fa-bed"),
        NUTRITION("Питание", "fas fa-apple-alt"),
        SOCIAL("Социальное", "fas fa-users"),
        HOBBY("Хобби", "fas fa-palette"),
        FINANCE("Финансы", "fas fa-coins"),
        OTHER("Другое", "fas fa-folder");

        private final String displayName;
        private final String icon;

        Category(String displayName, String icon) {
            this.displayName = displayName;
            this.icon = icon;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getIcon() {
            return icon;
        }
    }

    public enum Difficulty {
        EASY(5, "Легкий", "#22c55e"),      // 5 XP
        MEDIUM(10, "Средний", "#3b82f6"),  // 10 XP
        HARD(20, "Сложный", "#f59e0b"),    // 20 XP
        EXTREME(50, "Экстремальный", "#ef4444"); // 50 XP

        private final int baseXp;
        private final String displayName;
        private final String colorCode;

        Difficulty(int baseXp, String displayName, String colorCode) {
            this.baseXp = baseXp;
            this.displayName = displayName;
            this.colorCode = colorCode;
        }

        public int getBaseXp() {
            return baseXp;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getColorCode() {
            return colorCode;
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (startDate == null) {
            startDate = LocalDate.now();
        }
        if (rewardXp == null || rewardXp == 0) {
            rewardXp = difficulty != null ? difficulty.getBaseXp() : 10;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}