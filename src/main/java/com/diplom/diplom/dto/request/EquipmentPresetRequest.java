package com.diplom.diplom.dto.request;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class EquipmentPresetRequest {
    private String name;
    private String weaponCode;
    private String armorCode;
    private String helmetCode;
    private String accessoryCode;
}
