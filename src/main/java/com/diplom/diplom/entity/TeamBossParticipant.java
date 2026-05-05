package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "team_boss_participants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamBossParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boss_id", nullable = false)
    private TeamBoss boss;

    @Column(name = "damage_dealt", nullable = false)
    private Integer damageDealt = 0;

    @Column(name = "participation_date", nullable = false)
    private LocalDateTime participationDate;

    @PrePersist
    protected void onCreate() {
        participationDate = LocalDateTime.now();
    }
}