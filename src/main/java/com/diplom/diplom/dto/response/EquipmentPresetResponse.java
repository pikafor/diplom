package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class EquipmentPresetResponse {
    private Long id;
    private String name;
    private String weaponCode;
    private String weaponName;
    private String armorCode;
    private String armorName;
    private String helmetCode;
    private String helmetName;
    private String accessoryCode;
    private String accessoryName;
    private LocalDateTime createdAt;
    private Boolean isActive;
}
