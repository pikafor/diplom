package com.diplom.diplom.repository;

import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByUser(User user);

    Optional<UserAchievement> findByUserAndAchievementId(User user, Long achievementId);

    @Query("SELECT COUNT(ua) FROM UserAchievement ua WHERE ua.user = :user")
    long countByUser(@Param("user") User user);

    boolean existsByUserAndAchievementId(User user, Long achievementId);
}