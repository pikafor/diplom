package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.DailyBonusResponse;
import com.diplom.diplom.entity.DailyBonus;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.DailyBonusRepository;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.DailyBonusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DailyBonusServiceImpl implements DailyBonusService {

    private final DailyBonusRepository bonusRepository;
    private final UserRepository userRepository;

    private static final List<Integer> BONUS_STEPS = List.of(1, 2, 3, 4, 5, 6, 7);
    private static final List<Integer> COIN_REWARDS = List.of(10, 20, 30, 50, 80, 120, 200);
    private static final List<Integer> XP_REWARDS = List.of(5, 10, 15, 25, 40, 60, 100);

    @Override
    public DailyBonusResponse getBonusStatus(User user) {
        LocalDate today = LocalDate.now();
        checkAndResetStreak(user, today);

        Integer dayNumber = user.getCurrentStreak() + 1;
        if (dayNumber > 7) {
            dayNumber = 7;
        }

        boolean available = user.getLastLoginDate() == null || 
                          !user.getLastLoginDate().equals(today);

        Integer coinReward = getCoinReward(dayNumber);
        Integer xpReward = getXpReward(dayNumber);

        DailyBonusResponse response = new DailyBonusResponse();
        response.setDayNumber(dayNumber);
        response.setCoinsReward(coinReward);
        response.setXpReward(xpReward);
        response.setAvailable(available);
        response.setCurrentStreak(user.getCurrentStreak());

        return response;
    }

    @Override
    public DailyBonusResponse claimDailyBonus(User user) {
        LocalDate today = LocalDate.now();
        checkAndResetStreak(user, today);

        if (user.getLastLoginDate() != null && user.getLastLoginDate().equals(today)) {
            throw new BusinessException("Вы уже получили бонус сегодня");
        }

        Integer dayNumber = user.getCurrentStreak() + 1;
        if (dayNumber > 7) {
            dayNumber = 7;
        }

        Integer coinReward = getCoinReward(dayNumber);
        Integer xpReward = getXpReward(dayNumber);

        // Начисляем награду
        user.setCurrentStreak(user.getCurrentStreak() + 1);
        user.setLastLoginDate(today);

        // Добавляем монеты
        if (user.getCurrency() == null) {
            user.setCurrency(new com.diplom.diplom.entity.UserCurrency());
            user.getCurrency().setUser(user);
        }
        user.getCurrency().setCoins(user.getCurrency().getCoins() + coinReward);

        // Добавляем опыт
        user.setXp(user.getXp() + xpReward);
        user.setTotalXp(user.getTotalXp() + xpReward);

        userRepository.save(user);

        DailyBonusResponse response = new DailyBonusResponse();
        response.setDayNumber(dayNumber);
        response.setCoinsReward(coinReward);
        response.setXpReward(xpReward);
        response.setAvailable(false);
        response.setCurrentStreak(user.getCurrentStreak());

        return response;
    }

    @Override
    public void checkAndResetStreak(User user, LocalDate currentDate) {
        if (user.getLastLoginDate() == null) {
            return;
        }

        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(user.getLastLoginDate(), currentDate);
        if (daysBetween > 1) {
            user.setCurrentStreak(0);
        }
    }

    @Override
    public List<DailyBonusResponse> getAllBonuses() {
        return BONUS_STEPS.stream().map(day -> {
            DailyBonusResponse response = new DailyBonusResponse();
            response.setDayNumber(day);
            response.setCoinsReward(getCoinReward(day));
            response.setXpReward(getXpReward(day));
            response.setAvailable(true);
            return response;
        }).collect(Collectors.toList());
    }

    private Integer getCoinReward(Integer dayNumber) {
        if (dayNumber <= 0 || dayNumber > 7) {
            return 0;
        }
        return COIN_REWARDS.get(dayNumber - 1);
    }

    private Integer getXpReward(Integer dayNumber) {
        if (dayNumber <= 0 || dayNumber > 7) {
            return 0;
        }
        return XP_REWARDS.get(dayNumber - 1);
    }
}