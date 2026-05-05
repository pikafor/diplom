package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "guilds")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Guild {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "icon_url", length = 200)
    private String iconUrl;

    @Column(nullable = false)
    private Integer level = 1;

    @Column(name = "current_xp", nullable = false)
    private Integer currentXp = 0;

    @Column(name = "total_xp", nullable = false)
    private Integer totalXp = 0;

    @Column(name = "member_count", nullable = false)
    private Integer memberCount = 0;

    @Column(name = "max_members", nullable = false)
    private Integer maxMembers = 50;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id", nullable = false)
    private User leader;

    @OneToMany(mappedBy = "guild", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GuildMember> members = new ArrayList<>();

    // @OneToMany(mappedBy = "guild", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private List<Achievement> achievements = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        memberCount = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}