package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "guild_members")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuildMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guild_id", nullable = false)
    private Guild guild;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "join_date", nullable = false)
    private LocalDateTime joinDate;

    @Column(name = "tasks_completed")
    private Integer tasksCompleted = 0;

    @Column(name = "total_xp_earned")
    private Integer totalXpEarned = 0;

    @Column(name = "last_active")
    private LocalDateTime lastActive;

    public enum Role {
        LEADER, OFFICER, MEMBER, RECRUIT
    }

    @PrePersist
    protected void onCreate() {
        joinDate = LocalDateTime.now();
        lastActive = LocalDateTime.now();
    }
}