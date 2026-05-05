package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    private ChallengeType challengeType; // DAILY, WEEKLY, MONTHLY

    @Enumerated(EnumType.STRING)
    private RequirementType requirementType; // COMPLETE_TASKS, EARN_XP, STREAK_DAYS, COMPLETE_HABITS

    private Integer requirementValue;

    private Integer rewardXp;
    private Integer rewardCoins;
    private Integer rewardGems;

    private String icon;

    private LocalDate startDate;
    private LocalDate endDate;

    public enum ChallengeType {
        DAILY, WEEKLY, MONTHLY, SPECIAL
    }

    public enum RequirementType {
        COMPLETE_TASKS, EARN_XP, STREAK_DAYS, COMPLETE_HABITS, LOGIN_DAYS
    }
}