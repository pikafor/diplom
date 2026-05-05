package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "pets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String petType = "baby_dragon"; // dragon, cat, dog, phoenix

    private String petName;

    @Column(nullable = false)
    private Integer happiness = 100; // 0-100

    @Column(nullable = false)
    private Integer energy = 100; // 0-100

    @Column(nullable = false)
    private Integer level = 1;

    @Column(nullable = false)
    private Integer xp = 0;

    private String accessories; // JSON: {"hat": "crown", "cape": "royal"}

    @Column(name = "last_fed_at")
    private java.time.LocalDateTime lastFedAt;

    @Column(name = "last_played_at")
    private java.time.LocalDateTime lastPlayedAt;
}