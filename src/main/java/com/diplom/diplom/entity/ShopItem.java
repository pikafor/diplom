package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "shop_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShopItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    private ItemType itemType;

    @Enumerated(EnumType.STRING)
    private Rarity rarity = Rarity.COMMON;

    private Integer priceCoins;
    private Integer priceGems;

    private String icon;
    private String previewImage;

    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON с характеристиками предмета

    private Boolean isLimited = false;
    private LocalDate expiresAt;
    
    @Column(nullable = false)
    private Integer levelRequirement = 1; // Минимальный уровень для использования
    
    private Integer bonusXp = 0; // Бонус к получаемому XP
    private Integer bonusCoins = 0; // Бонус к получаемым монетам

    public enum ItemType {
        AVATAR_SKIN,      // Скины для аватара
        WEAPON,           // Оружие
        ARMOR,            // Броня
        HELMET,           // Шлемы
        ACCESSORY,        // Аксессуары (кольца, амулеты и т.д.)
        POWERUP,          // Усиления и бусты
        EMOTE,            // Эмоции
        BACKGROUND,       // Фоны
        PET_SKIN,         // Скины для питомцев
        THEME             // Темы оформления
    }
    
    public enum Rarity {
        COMMON,           // Обычное (серый)
        UNCOMMON,         // Необычное (зеленый)
        RARE,             // Редкое (синий)
        EPIC,             // Эпическое (фиолетовый)
        LEGENDARY,        // Легендарное (оранжевый)
        MYTHIC            // Мифическое (красный)
    }
}