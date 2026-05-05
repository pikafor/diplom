package com.diplom.diplom.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(nullable = false)
    private Boolean completed = false;

    @Column(name = "xp_reward")
    private Integer xpReward;

    @Column(name = "coin_reward")
    private Integer coinReward = 0;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    @Column(name = "actual_minutes")
    private Integer actualMinutes;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "task_tags", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_type")
    private RecurrenceType recurrenceType;

    @Column(name = "recurrence_value")
    private Integer recurrenceValue;

    @Column(name = "parent_task_id")
    private Long parentTaskId;

    @Column(name = "is_recurring")
    private Boolean isRecurring = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private TaskGroup group;

    public enum Priority {
        TRIVIAL(5, "Тривиальный", "#9ca3af"),
        LOW(10, "Низкий", "#22c55e"),
        MEDIUM(25, "Средний", "#3b82f6"),
        HIGH(50, "Высокий", "#f59e0b"),
        CRITICAL(100, "Критический", "#ef4444");

        private final int xpReward;
        private final String displayName;
        private final String colorCode;

        Priority(int xpReward, String displayName, String colorCode) {
            this.xpReward = xpReward;
            this.displayName = displayName;
            this.colorCode = colorCode;
        }

        public int getXpReward() {
            return xpReward;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getColorCode() {
            return colorCode;
        }
    }

    public enum Category {
        WORK("Работа", "fas fa-briefcase"),
        STUDY("Учеба", "fas fa-graduation-cap"),
        HEALTH("Здоровье", "fas fa-heartbeat"),
        FITNESS("Спорт", "fas fa-dumbbell"),
        FINANCE("Финансы", "fas fa-coins"),
        SOCIAL("Социальное", "fas fa-users"),
        HOBBY("Хобби", "fas fa-palette"),
        HOME("Дом", "fas fa-home"),
        PERSONAL("Личное", "fas fa-user"),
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

    public enum RecurrenceType {
        DAILY,      // Ежедневно
        WEEKLY,     // Еженедельно
        MONTHLY,    // Ежемесячно
        YEARLY,     // Ежегодно
        CUSTOM      // Пользовательский (какие N дней)
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (priority != null) {
            this.xpReward = priority.getXpReward();
        }
        if (category == null) {
            this.category = Category.OTHER;
        }
    }
}