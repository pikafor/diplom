package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AvatarResponse {
    private String avatarType;
    private String avatarName;
    private Integer avatarLevel;
    private Integer avatarXp;
    private Integer nextLevelXp;
    private Integer progressPercent;
    private String equipment;
    private String skinColor;
    private String hairStyle;
    private String hairColor;
    private Integer winsCount;
    private Integer streakDays;
    private String equippedWeapon;
    private String equippedHelmet;
    private String equippedArmor;
    private String equippedAccessory;
}