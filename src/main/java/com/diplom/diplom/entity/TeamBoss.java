package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "team_bosses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamBoss {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "icon_url", length = 200)
    private String iconUrl;

    @Column(name = "current_health", nullable = false)
    private Integer currentHealth;

    @Column(name = "max_health", nullable = false)
    private Integer maxHealth;

    @Column(name = "level", nullable = false)
    private Integer level = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "stage", nullable = false)
    private Integer stage = 1;

    @Column(name = "total_stages", nullable = false)
    private Integer totalStages = 1;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "reward_id")
    private Achievement reward;

    @OneToMany(mappedBy = "boss", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TeamBossParticipant> participants = new ArrayList<>();

    public enum Status {
        ACTIVE, DEFEATED, INACTIVE
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}