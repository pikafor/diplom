package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.ActivityFeedResponse;
import com.diplom.diplom.entity.SocialFeed;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserAchievement;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.SocialFeedRepository;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.SocialFeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SocialFeedServiceImpl implements SocialFeedService {

    private final SocialFeedRepository feedRepository;
    private final UserRepository userRepository;

    private static final long MIN_SHARE_INTERVAL_HOURS = 1; // Минимальный интервал между шерингом достижений

    @Override
    public ActivityFeedResponse publishActivity(User user, SocialFeed.ActivityType type, String content, Long targetId) {
        SocialFeed feed = new SocialFeed();
        feed.setUser(user);
        feed.setType(type);
        feed.setContent(content);
        feed.setTargetId(targetId);
        feed.setIsPublic(true);
        
        feed = feedRepository.save(feed);
        
        return mapToResponse(feed);
    }

    @Override
    public ActivityFeedResponse getFeedEntry(Long feedId) {
        SocialFeed feed = findFeedEntryById(feedId);
        return mapToResponse(feed);
    }

    @Override
    public List<ActivityFeedResponse> getUserFeed(Long userId, int page, int size) {
        // Простая пагинация в памяти (для production нужна пагинация на уровне БД)
        List<SocialFeed> feeds = feedRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, feeds.size());
        
        if (fromIndex > feeds.size()) {
            return List.of();
        }
        
        return feeds.subList(fromIndex, toIndex).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<ActivityFeedResponse> getFriendsFeed(User user, int page, int size) {
        // Для реализации нужно сначала добавить метод в UserRepository
        // List<Long> friendIds = userRepository.findFriendsIdsByUserId(user.getId());
        
        // Пока возвращаем пустой список
        return List.of();
    }

    @Override
    public List<ActivityFeedResponse> getGuildFeed(Long guildId, int page, int size) {
        // Для production нужно будет добавить репозиторий для получения активности гильдии
        // Пока возвращаем пустой список
        return List.of();
    }

    @Override
    public List<ActivityFeedResponse> getGlobalFeed(int page, int size) {
        ZonedDateTime oneWeekAgo = ZonedDateTime.now().minusWeeks(1);
        List<SocialFeed> feeds = feedRepository.findRecentByDate(oneWeekAgo);
        
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, feeds.size());
        
        if (fromIndex > feeds.size()) {
            return List.of();
        }
        
        return feeds.subList(fromIndex, toIndex).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Override
    public long countUserSharesSince(User user, long hours) {
        ZonedDateTime since = ZonedDateTime.now().minusHours(hours);
        return feedRepository.countUserAchievementShares(user.getId(), since);
    }

    @Override
    public SocialFeed findFeedEntryById(Long feedId) {
        return feedRepository.findById(feedId)
            .orElseThrow(() -> new BusinessException("Запись в ленте не найдена"));
    }
    
    @Override
    public ActivityFeedResponse shareAchievement(User user, Long achievementId) {
        // Находим достижение пользователя
        UserAchievement userAchievement = userRepository.findUserAchievement(user.getId(), achievementId)
            .orElseThrow(() -> new BusinessException("Достижение не найдено"));
            
        // Проверяем, не шерил ли пользователь недавно
        if (user.getLastSharedAchievement() != null) {
            ZonedDateTime lastShare = user.getLastSharedAchievement();
            ZonedDateTime now = ZonedDateTime.now();
            long hoursSinceLastShare = java.time.Duration.between(lastShare, now).toHours();
            
            if (hoursSinceLastShare < MIN_SHARE_INTERVAL_HOURS) {
                throw new BusinessException("Слишком частый шеринг. Подождите " + 
                    (MIN_SHARE_INTERVAL_HOURS - hoursSinceLastShare) + " часов.");
            }
        }
        
        // Создаем запись в ленте
        String content = String.format("Я только что получил достижение: '%s'! %s", 
            userAchievement.getAchievement().getTitle(),
            userAchievement.getAchievement().getDescription());
        
        SocialFeed feed = new SocialFeed();
        feed.setUser(user);
        feed.setType(SocialFeed.ActivityType.ACHIEVEMENT_UNLOCKED);
        feed.setContent(content);
        feed.setTargetId(userAchievement.getAchievement().getId());
        feed.setIsPublic(true);
        
        feed = feedRepository.save(feed);
        
        // Обновляем время последнего шеринга
        user.setLastSharedAchievement(ZonedDateTime.now());
        userRepository.save(user);
        
        return ActivityFeedResponse.builder()
            .id(feed.getId())
            .username(user.getUsername())
            .avatarType("default")
            .activityType(feed.getType().name())
            .message(feed.getContent())
            .createdAt(feed.getCreatedAt().toLocalDateTime())
            .build();
    }
    
    private ActivityFeedResponse mapToResponse(SocialFeed feed) {
        return ActivityFeedResponse.builder()
            .id(feed.getId())
            .username(feed.getUser().getUsername())
            .avatarType("default")
            .activityType(feed.getType().name())
            .message(feed.getContent())
            .createdAt(feed.getCreatedAt().toLocalDateTime())
            .build();
    }
}