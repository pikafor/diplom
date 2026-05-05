package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.AchievementResponse;
import com.diplom.diplom.entity.*;
import com.diplom.diplom.mapper.AchievementMapper;
import com.diplom.diplom.repository.*;
import com.diplom.diplom.service.AchievementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AchievementServiceImpl implements AchievementService {

    private final AchievementRepository achievementRepository;
    private final TaskRepository taskRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final PetRepository petRepository;
    private final PomodoroSessionRepository pomodoroSessionRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final AchievementMapper achievementMapper;

    @Override
    @Transactional
    public void checkAndUnlockAchievements(User user) {
        List<Achievement> allAchievements = achievementRepository.findAll();
        long completedTasks = taskRepository.countByUserAndCompleted(user, true);

        for (Achievement achievement : allAchievements) {
            boolean alreadyUnlocked = userAchievementRepository.existsByUserAndAchievementId(user, achievement.getId());

            if (!alreadyUnlocked && isAchievementUnlocked(user, achievement, completedTasks)) {
                unlockAchievement(user, achievement);
            }
        }
    }

    @Override
    public void checkStreakAchievements(User user, int streakDays) {
        List<Achievement> streakAchievements = achievementRepository.findByConditionType(Achievement.ConditionType.STREAK);

        for (Achievement achievement : streakAchievements) {
            boolean alreadyUnlocked = userAchievementRepository.existsByUserAndAchievementId(user, achievement.getId());

            if (!alreadyUnlocked && streakDays >= achievement.getConditionValue()) {
                unlockAchievement(user, achievement);
            }
        }
    }

    @Override
    public void checkPetAchievements(User user, int petLevel) {
        List<Achievement> petAchievements = achievementRepository.findByConditionType(Achievement.ConditionType.PET_LEVEL);

        for (Achievement achievement : petAchievements) {
            boolean alreadyUnlocked = userAchievementRepository.existsByUserAndAchievementId(user, achievement.getId());

            if (!alreadyUnlocked && petLevel >= achievement.getConditionValue()) {
                unlockAchievement(user, achievement);
            }
        }
    }

    @Override
    public void checkPomodoroAchievements(User user, int pomodoroCount) {
        List<Achievement> pomodoroAchievements = achievementRepository.findByConditionType(Achievement.ConditionType.POMODORO_COUNT);

        for (Achievement achievement : pomodoroAchievements) {
            boolean alreadyUnlocked = userAchievementRepository.existsByUserAndAchievementId(user, achievement.getId());

            if (!alreadyUnlocked && pomodoroCount >= achievement.getConditionValue()) {
                unlockAchievement(user, achievement);
            }
        }
    }

    @Override
    public void checkCurrencyAchievements(User user, int totalCoins) {
        List<Achievement> currencyAchievements = achievementRepository.findByConditionType(Achievement.ConditionType.TOTAL_COINS);

        for (Achievement achievement : currencyAchievements) {
            boolean alreadyUnlocked = userAchievementRepository.existsByUserAndAchievementId(user, achievement.getId());

            if (!alreadyUnlocked && totalCoins >= achievement.getConditionValue()) {
                unlockAchievement(user, achievement);
            }
        }
    }

    private boolean isAchievementUnlocked(User user, Achievement achievement, long completedTasks) {
        switch (achievement.getConditionType()) {
            case COMPLETED_TASKS:
                return completedTasks >= achievement.getConditionValue();
            case TOTAL_XP:
                return user.getTotalXp() >= achievement.getConditionValue();
            case LEVEL:
                return user.getLevel() >= achievement.getConditionValue();
            case STREAK:
                Integer streak = user.getStreakDays();
                return streak != null && streak >= achievement.getConditionValue();
            case PET_LEVEL:
                return petRepository.findByUser(user)
                        .map(pet -> pet.getLevel() >= achievement.getConditionValue())
                        .orElse(false);
            case POMODORO_COUNT:
                int pomodoroCount = pomodoroSessionRepository.countByUserAndCompleted(user, true);
                return pomodoroCount >= achievement.getConditionValue();
            case TOTAL_COINS:
                return userCurrencyRepository.findByUser(user)
                        .map(currency -> currency.getTotalCoinsEarned() >= achievement.getConditionValue())
                        .orElse(false);
            default:
                return false;
        }
    }

    private void unlockAchievement(User user, Achievement achievement) {
        UserAchievement userAchievement = new UserAchievement();
        userAchievement.setUser(user);
        userAchievement.setAchievement(achievement);
        userAchievementRepository.save(userAchievement);

        log.info("🏆 User {} unlocked achievement: {}", user.getUsername(), achievement.getTitle());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AchievementResponse> getAllAchievements(User user) {
        List<Achievement> allAchievements = achievementRepository.findAll();

        return allAchievements.stream()
                .map(achievement -> {
                    boolean unlocked = userAchievementRepository.existsByUserAndAchievementId(user, achievement.getId());
                    AchievementResponse response = achievementMapper.toResponse(achievement);
                    response.setUnlocked(unlocked);
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AchievementResponse> getUserAchievements(User user) {
        return userAchievementRepository.findByUser(user)
                .stream()
                .map(ua -> {
                    AchievementResponse response = achievementMapper.toResponse(ua.getAchievement());
                    response.setUnlocked(true);
                    return response;
                })
                .collect(Collectors.toList());
    }
}