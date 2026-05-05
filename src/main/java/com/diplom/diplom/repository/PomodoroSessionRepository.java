package com.diplom.diplom.repository;

import com.diplom.diplom.entity.PomodoroSession;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PomodoroSessionRepository extends JpaRepository<PomodoroSession, Long> {
    List<PomodoroSession> findByUserOrderByStartedAtDesc(User user);

    @Query("SELECT COUNT(p) FROM PomodoroSession p WHERE p.user = :user AND p.completed = true")
    int countByUserAndCompleted(@Param("user") User user, @Param("completed") boolean completed);

    @Query("SELECT COUNT(p) FROM PomodoroSession p WHERE p.user = :user AND p.startedAt BETWEEN :start AND :end")
    int countByUserAndStartedAtBetween(@Param("user") User user,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end);
}