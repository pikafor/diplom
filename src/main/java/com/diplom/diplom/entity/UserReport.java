package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false)
    private String reportType; // WEEKLY, MONTHLY, CUSTOM

    private LocalDate startDate;
    private LocalDate endDate;

    private Integer totalTasks;
    private Integer completedTasks;
    private Integer xpGained;
    private Integer coinsGained;
    private Integer streakDays;
    private Double productivityScore;

    @Column(columnDefinition = "TEXT")
    private String aiInsights;

    private String reportFormat; // SUMMARY, DETAILED, ANALYTICAL

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}