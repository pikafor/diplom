package com.diplom.diplom.repository;

import com.diplom.diplom.entity.SocialFeed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface SocialFeedRepository extends JpaRepository<SocialFeed, Long> {
    
    @Query("SELECT sf FROM SocialFeed sf WHERE sf.user.id = :userId ORDER BY sf.createdAt DESC")
    List<SocialFeed> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    @Query("SELECT sf FROM SocialFeed sf WHERE sf.user.id = :userId AND sf.type = :type ORDER BY sf.createdAt DESC")
    List<SocialFeed> findByUserIdAndTypeOrderByCreatedAtDesc(@Param("userId") Long userId, @Param("type") SocialFeed.ActivityType type);
    
    @Query("SELECT sf FROM SocialFeed sf WHERE sf.user.id IN :userIds ORDER BY sf.createdAt DESC")
    List<SocialFeed> findByUserIdsOrderByCreatedAtDesc(@Param("userIds") List<Long> userIds);
    
    @Query("SELECT sf FROM SocialFeed sf WHERE sf.user.id IN :userIds AND sf.type = :type ORDER BY sf.createdAt DESC")
    List<SocialFeed> findByUserIdsAndTypeOrderByCreatedAtDesc(@Param("userIds") List<Long> userIds, @Param("type") SocialFeed.ActivityType type);
    
    @Query("SELECT sf FROM SocialFeed sf WHERE sf.createdAt >= :since ORDER BY sf.createdAt DESC")
    List<SocialFeed> findRecentByDate(@Param("since") ZonedDateTime since);
    
    @Query("SELECT COUNT(sf) FROM SocialFeed sf WHERE sf.user.id = :userId AND sf.type = 'ACHIEVEMENT_UNLOCKED' AND sf.createdAt >= :since")
    long countUserAchievementShares(@Param("userId") Long userId, @Param("since") ZonedDateTime since);
}