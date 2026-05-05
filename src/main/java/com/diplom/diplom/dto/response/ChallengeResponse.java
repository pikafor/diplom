package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChallengeResponse {
    private Long id;
    private String title;
    private String description;
    private String challengeType;
    private String requirementType;
    private Integer requirementValue;
    private Integer progress;
    private Integer rewardXp;
    private Integer rewardCoins;
    private Integer rewardGems;
    private Boolean completed;
    private Boolean claimed;
    private String icon;
}