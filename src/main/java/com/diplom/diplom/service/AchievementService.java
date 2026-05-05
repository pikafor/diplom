package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.AchievementResponse;
import com.diplom.diplom.entity.User;
import java.util.List;

public interface AchievementService {

    void checkAndUnlockAchievements(User user);

    List<AchievementResponse> getAllAchievements(User user);

    List<AchievementResponse> getUserAchievements(User user);

    // Новые методы
    void checkStreakAchievements(User user, int streakDays);

    void checkPetAchievements(User user, int petLevel);

    void checkPomodoroAchievements(User user, int pomodoroCount);

    void checkCurrencyAchievements(User user, int totalCoins);
}