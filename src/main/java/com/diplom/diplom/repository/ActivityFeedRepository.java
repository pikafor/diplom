package com.diplom.diplom.repository;

import com.diplom.diplom.entity.ActivityFeed;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ActivityFeedRepository extends JpaRepository<ActivityFeed, Long> {
    List<ActivityFeed> findByUserOrderByCreatedAtDesc(User user);
    List<ActivityFeed> findByUserAndIsPublicTrueOrderByCreatedAtDesc(User user);

    @Query("SELECT a FROM ActivityFeed a WHERE a.user.id IN :friendIds ORDER BY a.createdAt DESC")
    List<ActivityFeed> findByFriends(@Param("friendIds") List<Long> friendIds);
}