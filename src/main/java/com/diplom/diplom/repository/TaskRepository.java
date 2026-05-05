package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.group WHERE t.user = :user ORDER BY t.createdAt DESC")
    List<Task> findByUserOrderByCreatedAtDesc(User user);
    
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.group WHERE t.user = :user AND t.completed = false ORDER BY t.priority DESC, t.createdAt ASC")
    List<Task> findByUserAndCompletedOrderByPriority(User user, boolean completed);
    
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.group WHERE t.user = :user AND t.completed = true ORDER BY t.completedAt DESC")
    List<Task> findByUserAndCompletedOrderByCompletedAtDesc(User user, boolean completed);
    
    List<Task> findByUserAndCompletedFalseAndDueDateBefore(User user, LocalDate dueDate);
    
    List<Task> findByUserAndCategory(User user, Task.Category category);
    
    List<Task> findByUserAndDueDateAndCompleted(User user, LocalDate dueDate, boolean completed);
    
    List<Task> findByUserAndDueDateBetweenAndCompleted(User user, LocalDate startDate, LocalDate endDate, boolean completed);
    
    List<Task> findByUserAndIsRecurring(User user, boolean isRecurring);
    
    List<Task> findByUser(User user);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.user = :user AND t.completed = :completed")
    long countByUserAndCompleted(@Param("user") User user, @Param("completed") boolean completed);

    @Query("SELECT COUNT(t) > 0 FROM Task t WHERE t.user = :user AND t.completedAt BETWEEN :start AND :end")
    boolean existsByUserAndCompletedAtBetween(@Param("user") User user,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);
                                              
    @Query("SELECT t FROM Task t WHERE t.user = :user AND t.completed = false ORDER BY t.priority DESC, t.createdAt ASC")
    List<Task> findActiveTasksByPriority(@Param("user") User user);

    @Query("SELECT t FROM Task t WHERE t.user = :user AND t.completedAt BETWEEN :start AND :end")
    List<Task> findByUserAndCompletedAtBetween(@Param("user") User user,
                                               @Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end);
}