package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "avatars")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Avatar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String avatarType = "warrior";

    private String avatarName;

    @Column(nullable = false)
    private Integer avatarLevel = 1;

    @Column(nullable = false)
    private Integer avatarXp = 0;

    @Column(columnDefinition = "TEXT")
    private String equipment; // JSON: {"head": "leather_helmet", "weapon": "steel_sword"}

    @Column(columnDefinition = "TEXT")
    private String unlockedItems; // JSON массив кодов предметов

    private String skinColor = "default";
    private String hairStyle = "default";
    private String hairColor = "brown";

    @Column(nullable = false)
    private Integer winsCount = 0;

    @Column(nullable = false)
    private Integer streakDays = 0;

    @Column(name = "last_streak_update")
    private java.time.LocalDate lastStreakUpdate;

    @Column(name = "equipped_weapon")
    private String equippedWeapon;

    @Column(name = "equipped_helmet")
    private String equippedHelmet;

    @Column(name = "equipped_armor")
    private String equippedArmor;

    @Column(name = "equipped_accessory")
    private String equippedAccessory;
}