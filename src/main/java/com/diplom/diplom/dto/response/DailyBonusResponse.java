package com.diplom.diplom.dto.response;

import lombok.Data;

@Data
public class DailyBonusResponse {
    private Integer dayNumber;
    private Integer coinsReward;
    private Integer xpReward;
    private Boolean available;
    private Integer currentStreak;
}