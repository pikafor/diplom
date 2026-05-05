package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.DailyBonusResponse;
import com.diplom.diplom.entity.User;

import java.time.LocalDate;
import java.util.List;

public interface DailyBonusService {
    
    DailyBonusResponse getBonusStatus(User user);
    
    DailyBonusResponse claimDailyBonus(User user);
    
    void checkAndResetStreak(User user, LocalDate currentDate);
    
    List<DailyBonusResponse> getAllBonuses();
}