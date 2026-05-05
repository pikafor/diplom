package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DashboardExtendedResponse {
    private UserProfileResponse profile;
    private AvatarResponse avatar;
    private CurrencyResponse currency;
    private PetResponse pet;
    private List<ChallengeResponse> dailyChallenges;
    private List<ActivityFeedResponse> recentActivity;
    private List<TaskResponse> todayTasks;
    private List<HabitResponse> habits;
    private List<AchievementResponse> achievements;
}