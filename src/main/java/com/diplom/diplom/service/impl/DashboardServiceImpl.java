package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.*;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserService userService;
    private final AvatarService avatarService;
    private final PetService petService;
    private final HabitService habitService;
    private final TaskService taskService;
    private final AchievementService achievementService;
    private final ShopService shopService;

    @Override
    @Transactional(readOnly = true)
    public DashboardExtendedResponse getDashboardData(User user) {
        UserProfileResponse profile = userService.getUserProfile(user);
        AvatarResponse avatar = avatarService.getAvatar(user);
        PetResponse pet = petService.getPet(user);
        List<HabitResponse> habits = habitService.getUserHabits(user);
        List<TaskResponse> todayTasks = taskService.getActiveTasks(user);
        List<AchievementResponse> achievements = achievementService.getUserAchievements(user);
        CurrencyResponse currency = shopService.getCurrency(user);

        List<ChallengeResponse> dailyChallenges = getDailyChallenges(user);
        List<ActivityFeedResponse> recentActivity = getRecentActivity(user);

        return DashboardExtendedResponse.builder()
                .profile(profile)
                .avatar(avatar)
                .currency(currency)
                .pet(pet)
                .dailyChallenges(dailyChallenges)
                .recentActivity(recentActivity)
                .todayTasks(todayTasks)
                .habits(habits)
                .achievements(achievements)
                .build();
    }

    private List<ChallengeResponse> getDailyChallenges(User user) {
        return new ArrayList<>();
    }

    private List<ActivityFeedResponse> getRecentActivity(User user) {
        return new ArrayList<>();
    }
}