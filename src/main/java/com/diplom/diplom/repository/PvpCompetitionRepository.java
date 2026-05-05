package com.diplom.diplom.repository;

import com.diplom.diplom.entity.PvpCompetition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PvpCompetitionRepository extends JpaRepository<PvpCompetition, Long> {
    
    @Query("SELECT pc FROM PvpCompetition pc WHERE pc.period = :period AND pc.startDate <= :now AND pc.endDate >= :now")
    List<PvpCompetition> findCurrentByPeriod(@Param("period") PvpCompetition.Period period, @Param("now") LocalDateTime now);
    
    @Query("SELECT pc FROM PvpCompetition pc WHERE pc.startDate <= :now AND pc.endDate >= :now ORDER BY pc.type")
    List<PvpCompetition> findCurrentAll(@Param("now") LocalDateTime now);
    
    List<PvpCompetition> findByStartDateAfterOrderByStartDateAsc(LocalDateTime date);
    
    @Query("SELECT pc FROM PvpCompetition pc WHERE pc.type = :type AND pc.startDate <= :now AND pc.endDate >= :now")
    Optional<PvpCompetition> findCurrentByType(@Param("type") PvpCompetition.CompetitionType type, @Param("now") LocalDateTime now);
}