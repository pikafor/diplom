package com.diplom.diplom.repository;

import com.diplom.diplom.entity.TeamBoss;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeamBossRepository extends JpaRepository<TeamBoss, Long> {
    
    @Query("SELECT tb FROM TeamBoss tb WHERE tb.status = 'ACTIVE'")
    Optional<TeamBoss> findActiveBoss();
    
    @Query("SELECT tb FROM TeamBoss tb WHERE tb.status = 'ACTIVE' OR tb.status = 'DEFEATED'")
    java.util.List<TeamBoss> findActiveAndDefeated();
    
    @Query("SELECT MAX(tb.stage) FROM TeamBoss tb WHERE tb.status = 'DEFEATED'")
    Integer findHighestDefeatedStage();
    
    @Query("SELECT tb FROM TeamBoss tb WHERE tb.stage = :stage AND tb.status = 'INACTIVE'")
    Optional<TeamBoss> findBossByStage(@Param("stage") Integer stage);
}