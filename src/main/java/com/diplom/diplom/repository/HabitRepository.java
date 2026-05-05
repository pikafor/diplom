package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Habit;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    
    List<Habit> findByUserOrderByCreatedAtDesc(User user);
    
    @Query("SELECT h FROM Habit h WHERE h.user = :user AND h.isActive = true ORDER BY h.category ASC")
    List<Habit> findByUserAndIsActiveTrueOrderByCategory(User user);
    
    List<Habit> findByUserAndCategory(User user, Habit.Category category);
    
    @Query("SELECT h FROM Habit h WHERE h.user = :user AND h.endDate IS NOT NULL AND h.endDate < :today AND h.isActive = true")
    List<Habit> findOverdueHabits(@Param("user") User user, @Param("today") LocalDate today);
    
    List<Habit> findByUser(User user);
}