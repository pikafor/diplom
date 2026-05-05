package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "pvp_participants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PvpParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id", nullable = false)
    private PvpCompetition competition;

    @Column(name = "score", nullable = false)
    private Integer score = 0;

    @Column(name = "rank_position")
    private Integer rankPosition;

    @Column(name = "joined_at", nullable = false)
    private java.time.LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() {
        joinedAt = java.time.LocalDateTime.now();
    }
}