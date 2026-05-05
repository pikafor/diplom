package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "achievements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(length = 50)
    private String icon;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_type", nullable = false)
    private ConditionType conditionType;

    @Column(name = "condition_value", nullable = false)
    private Integer conditionValue;

    @Column(name = "reward_xp")
    private Integer rewardXp = 0;

    @Column(name = "reward_coins")
    private Integer rewardCoins = 0;

    @Enumerated(EnumType.STRING)
    private Category category = Category.OTHER;

    public enum ConditionType {
        COMPLETED_TASKS,
        TOTAL_XP,
        LEVEL,
        STREAK,
        PET_LEVEL,
        POMODORO_COUNT,
        TOTAL_COINS,
        HABIT_STREAK,
        EARLY_TASK,
        NIGHT_TASK,
        WEEKEND_TASKS,
        PERFECT_DAY,
        COMEBACK,
        ITEMS_OWNED,
        PET_HAPPINESS
    }

    public enum Category {
        TASKS,
        PROGRESSION,
        CONSISTENCY,
        PET,
        FOCUS,
        HABITS,
        WEALTH,
        SPECIAL,
        OTHER
    }
}