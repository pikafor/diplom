package com.diplom.diplom.repository;

import com.diplom.diplom.entity.PvpParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PvpParticipantRepository extends JpaRepository<PvpParticipant, Long> {
    
    @Query("SELECT pp FROM PvpParticipant pp WHERE pp.user.id = :userId AND pp.competition.id = :competitionId")
    Optional<PvpParticipant> findByUserIdAndCompetitionId(@Param("userId") Long userId, @Param("competitionId") Long competitionId);
    
    @Query("SELECT pp FROM PvpParticipant pp WHERE pp.competition.id = :competitionId ORDER BY pp.score DESC, pp.joinedAt ASC")
    List<PvpParticipant> findByCompetitionIdOrderByScoreDesc(@Param("competitionId") Long competitionId);
    
    @Query("SELECT pp FROM PvpParticipant pp WHERE pp.user.id = :userId AND pp.competition.id = :competitionId")
    Optional<PvpParticipant> findByUserAndCompetition(@Param("userId") Long userId, @Param("competitionId") Long competitionId);
    
    @Query("SELECT COUNT(pp) FROM PvpParticipant pp WHERE pp.competition.id = :competitionId AND pp.score > :userScore")
    int countHigherScores(@Param("competitionId") Long competitionId, @Param("userScore") Integer userScore);
    
    @Query("SELECT SUM(pp.score) FROM PvpParticipant pp WHERE pp.user.id = :userId")
    Integer sumUserScores(@Param("userId") Long userId);
    
    long countByCompetitionId(Long competitionId);
}