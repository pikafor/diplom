package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AchievementResponse {
    private Long id;
    private String code;
    private String title;
    private String description;
    private String icon;
    private Boolean unlocked;
    private String conditionType;
    private Integer conditionValue;
}