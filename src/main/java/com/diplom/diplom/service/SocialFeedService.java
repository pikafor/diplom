package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.ActivityFeedResponse;
import com.diplom.diplom.entity.SocialFeed;
import com.diplom.diplom.entity.User;

import java.util.List;
import java.util.Set;

public interface SocialFeedService {
    
    ActivityFeedResponse publishActivity(User user, SocialFeed.ActivityType type, String content, Long targetId);
    
    ActivityFeedResponse getFeedEntry(Long feedId);
    
    List<ActivityFeedResponse> getUserFeed(Long userId, int page, int size);
    
    List<ActivityFeedResponse> getFriendsFeed(User user, int page, int size);
    
    List<ActivityFeedResponse> getGuildFeed(Long guildId, int page, int size);
    
    List<ActivityFeedResponse> getGlobalFeed(int page, int size);
    
    long countUserSharesSince(User user, long hours);
    
    ActivityFeedResponse shareAchievement(User user, Long achievementId);
    
    // Внутренние методы
    SocialFeed findFeedEntryById(Long feedId);
}