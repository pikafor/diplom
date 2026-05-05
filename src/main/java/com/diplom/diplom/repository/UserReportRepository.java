package com.diplom.diplom.repository;

import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserReportRepository extends JpaRepository<UserReport, Long> {

    List<UserReport> findByUserOrderByGeneratedAtDesc(User user);

    List<UserReport> findByUserAndReportTypeOrderByGeneratedAtDesc(User user, String reportType);

    @Query("SELECT r FROM UserReport r WHERE r.user = :user AND r.startDate >= :startDate AND r.endDate <= :endDate")
    List<UserReport> findByUserAndDateRange(@Param("user") User user,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    Optional<UserReport> findTopByUserAndReportTypeOrderByGeneratedAtDesc(User user, String reportType);
}