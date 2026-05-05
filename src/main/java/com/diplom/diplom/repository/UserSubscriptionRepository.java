package com.diplom.diplom.repository;

import com.diplom.diplom.entity.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    
    Optional<UserSubscription> findByUserIdAndStatus(Long userId, UserSubscription.Status status);
    
    List<UserSubscription> findByUserId(Long userId);
    
    @Query("SELECT us FROM UserSubscription us WHERE us.status = :status AND us.endDate <= :time")
    List<UserSubscription> findExpiredSubscriptions(@Param("status") UserSubscription.Status status, @Param("time") LocalDateTime time);
    
    @Query("SELECT us FROM UserSubscription us WHERE us.userId = :userId AND us.type = :type AND us.status = :status")
    Optional<UserSubscription> findByUserAndType(@Param("userId") Long userId, @Param("type") UserSubscription.SubscriptionType type, @Param("status") UserSubscription.Status status);
}