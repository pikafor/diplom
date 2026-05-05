package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class InventoryItemResponse {
    private Long id;
    private String code;
    private String name;
    private String description;
    private String icon;
    private String previewImage;
    private String itemType;
    private Rarity rarity;
    private Integer priceCoins;
    private Integer priceGems;
    private Boolean isEquipped;
    private Map<String, Object> stats;
    private Integer inventoryCount;
    
    public enum Rarity {
        COMMON,         // Обычное (серый)
        UNCOMMON,       // Необычное (зеленый)
        RARE,           // Редкое (синий)
        EPIC,           // Эпическое (фиолетовый)
        LEGENDARY,      // Легендарное (оранжевый)
        MYTHIC          // Мифическое (красный)
    }
}
