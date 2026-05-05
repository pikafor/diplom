package com.diplom.diplom.service.impl;

import com.diplom.diplom.entity.*;
import com.diplom.diplom.repository.*;
import com.diplom.diplom.service.AchievementService;
import com.diplom.diplom.service.GamificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class GamificationServiceImpl implements GamificationService {

    private static final int XP_PER_LEVEL = 100;
    private static final int COINS_PER_XP = 10;
    private static final int GEMS_PER_LEVEL = 10;

    private final UserRepository userRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final AvatarRepository avatarRepository;
    private final PetRepository petRepository;
    private final ActivityFeedRepository activityFeedRepository;
    private final TaskRepository taskRepository;
    private final AchievementService achievementService;

    @Override
    @Transactional
    public void addXp(User user, int xpAmount, String source) {
        if (xpAmount <= 0) return;

        log.debug("Adding {} XP to user {} from source: {}", xpAmount, user.getUsername(), source);

        user.setXp(user.getXp() + xpAmount);
        user.setTotalXp(user.getTotalXp() + xpAmount);

        int coinsEarned = xpAmount / COINS_PER_XP;
        if (coinsEarned > 0) {
            addCoins(user, coinsEarned, "XP_BONUS");
        }

        updateAvatarXp(user);
        updatePetHappiness(user, coinsEarned / 5);
        checkAndApplyLevelUp(user);
        updateStreak(user);

        createActivity(user, ActivityFeed.ActivityType.EARNED_XP,
                String.format("+%d XP за %s", xpAmount, source));

        achievementService.checkAndUnlockAchievements(user);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void addCoins(User user, int coinsAmount, String source) {
        if (coinsAmount <= 0) return;

        UserCurrency currency = userCurrencyRepository.findByUser(user)
                .orElseGet(() -> createUserCurrency(user));

        currency.setCoins(currency.getCoins() + coinsAmount);
        currency.setTotalCoinsEarned(currency.getTotalCoinsEarned() + coinsAmount);
        userCurrencyRepository.save(currency);

        log.debug("Added {} coins to user {} from source: {}", coinsAmount, user.getUsername(), source);

        createActivity(user, ActivityFeed.ActivityType.EARNED_COINS,
                String.format("+%d монет за %s", coinsAmount, source));
    }

    @Override
    @Transactional
    public void addGems(User user, int gemsAmount, String source) {
        if (gemsAmount <= 0) return;

        UserCurrency currency = userCurrencyRepository.findByUser(user)
                .orElseGet(() -> createUserCurrency(user));

        currency.setGems(currency.getGems() + gemsAmount);
        currency.setTotalGemsEarned(currency.getTotalGemsEarned() + gemsAmount);
        userCurrencyRepository.save(currency);

        log.debug("Added {} gems to user {} from source: {}", gemsAmount, user.getUsername(), source);

        createActivity(user, ActivityFeed.ActivityType.EARNED_GEMS,
                String.format("+%d гемов за %s", gemsAmount, source));
    }

    @Override
    public int getXpForNextLevel(User user) {
        return user.getLevel() * XP_PER_LEVEL;
    }

    @Override
    public int getProgressPercent(User user) {
        int nextLevelXp = getXpForNextLevel(user);
        return (user.getXp() * 100) / nextLevelXp;
    }

    @Override
    @Transactional
    public void updateStreak(User user) {
        LocalDate today = LocalDate.now();
        LocalDate lastStreakDate = user.getLastStreakUpdate();

        int currentStreak = user.getStreakDays() != null ? user.getStreakDays() : 0;

        if (lastStreakDate == null) {
            user.setStreakDays(1);
            user.setLastStreakUpdate(today);
        } else if (lastStreakDate.equals(today.minusDays(1))) {
            user.setStreakDays(currentStreak + 1);
            user.setLastStreakUpdate(today);

            if ((currentStreak + 1) % 7 == 0) {
                addGems(user, 5, "STREAK_BONUS");
                createActivity(user, ActivityFeed.ActivityType.STREAK_MILESTONE,
                        String.format("🎉 Серия %d дней! +5 гемов", currentStreak + 1));
            }
        } else if (!lastStreakDate.equals(today)) {
            user.setStreakDays(1);
            user.setLastStreakUpdate(today);
            createActivity(user, ActivityFeed.ActivityType.STREAK_BROKEN,
                    "Серия прервана. Начинаем новую!");
        }

        userRepository.save(user);
    }

    @Override
    public boolean hasCompletedTaskToday(User user) {
        LocalDate today = LocalDate.now();
        return taskRepository.existsByUserAndCompletedAtBetween(
                user, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }

    private void checkAndApplyLevelUp(User user) {
        int currentLevel = user.getLevel();
        int xpForNextLevel = currentLevel * XP_PER_LEVEL;
        int levelsGained = 0;

        while (user.getXp() >= xpForNextLevel) {
            user.setXp(user.getXp() - xpForNextLevel);
            user.setLevel(user.getLevel() + 1);
            levelsGained++;
            xpForNextLevel = user.getLevel() * XP_PER_LEVEL;

            addGems(user, GEMS_PER_LEVEL, "LEVEL_UP");

            createActivity(user, ActivityFeed.ActivityType.LEVEL_UP,
                    String.format("✨ Достигнут %d уровень! +%d гемов",
                            user.getLevel(), GEMS_PER_LEVEL));

            log.info("🎉 User {} leveled up to level {}!", user.getUsername(), user.getLevel());
        }

        if (levelsGained > 0) {
            userRepository.save(user);
        }
    }

    private void updateAvatarXp(User user) {
        Avatar avatar = avatarRepository.findByUser(user)
                .orElseGet(() -> createAvatar(user));

        avatar.setAvatarXp(avatar.getAvatarXp() + 1);

        int xpForNextLevel = avatar.getAvatarLevel() * 50;
        if (avatar.getAvatarXp() >= xpForNextLevel) {
            avatar.setAvatarXp(avatar.getAvatarXp() - xpForNextLevel);
            avatar.setAvatarLevel(avatar.getAvatarLevel() + 1);

            createActivity(user, ActivityFeed.ActivityType.AVATAR_LEVEL_UP,
                    String.format("Аватар достиг %d уровня!", avatar.getAvatarLevel()));
        }

        avatarRepository.save(avatar);
    }

    private void updatePetHappiness(User user, int amount) {
        Pet pet = petRepository.findByUser(user)
                .orElseGet(() -> createPet(user));

        int newHappiness = Math.min(100, Math.max(0, pet.getHappiness() + amount));
        pet.setHappiness(newHappiness);

        if (newHappiness < 20 && amount > 0) {
            createActivity(user, ActivityFeed.ActivityType.PET_SAD,
                    "Питомец грустный. Покормите или поиграйте с ним!");
        }

        petRepository.save(pet);
    }

    private void createActivity(User user, ActivityFeed.ActivityType type, String message) {
        ActivityFeed activity = new ActivityFeed();
        activity.setUser(user);
        activity.setActivityType(type);
        activity.setMetadata("{\"message\": \"" + message + "\"}");
        activity.setIsPublic(true);
        activityFeedRepository.save(activity);
    }

    private UserCurrency createUserCurrency(User user) {
        UserCurrency currency = new UserCurrency();
        currency.setUser(user);
        currency.setCoins(0);
        currency.setGems(0);
        currency.setTotalCoinsEarned(0);
        currency.setTotalGemsEarned(0);
        return userCurrencyRepository.save(currency);
    }

    private Avatar createAvatar(User user) {
        Avatar avatar = new Avatar();
        avatar.setUser(user);
        avatar.setAvatarType("warrior");
        avatar.setAvatarName(user.getUsername());
        avatar.setAvatarLevel(1);
        avatar.setAvatarXp(0);
        avatar.setWinsCount(0);
        avatar.setStreakDays(0);
        return avatarRepository.save(avatar);
    }

    private Pet createPet(User user) {
        Pet pet = new Pet();
        pet.setUser(user);
        pet.setPetType("baby_dragon");
        pet.setPetName(user.getUsername() + "'s dragon");
        pet.setHappiness(100);
        pet.setEnergy(100);
        pet.setLevel(1);
        pet.setXp(0);
        return petRepository.save(pet);
    }
}