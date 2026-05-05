package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Habit;
import com.diplom.diplom.entity.HabitCompletion;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HabitCompletionRepository extends JpaRepository<HabitCompletion, Long> {
    
    Optional<HabitCompletion> findByHabitAndUserAndCompletedDate(Habit habit, User user, LocalDate date);
    
    List<HabitCompletion> findByUserAndCompletedDateAfter(User user, LocalDate date);
    
    @Query("SELECT COUNT(hc) FROM HabitCompletion hc WHERE hc.user = :user AND hc.completedDate BETWEEN :start AND :end")
    long countByUserAndDateRange(@Param("user") User user, @Param("start") LocalDate start, @Param("end") LocalDate end);
    
    @Query("SELECT hc FROM HabitCompletion hc WHERE hc.user = :user AND hc.createdAt > :dateTime")
    List<HabitCompletion> findByUserAndCreatedAtAfter(User user, LocalDateTime dateTime);

    @Query("SELECT COUNT(hc) FROM HabitCompletion hc WHERE hc.habit = :habit AND hc.completedDate >= :startDate")
    long countByHabitAndDateRange(@Param("habit") Habit habit, @Param("startDate") LocalDate startDate);
}