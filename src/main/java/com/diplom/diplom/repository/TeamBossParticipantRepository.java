package com.diplom.diplom.repository;

import com.diplom.diplom.entity.TeamBossParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamBossParticipantRepository extends JpaRepository<TeamBossParticipant, Long> {
    
    @Query("SELECT tbp FROM TeamBossParticipant tbp WHERE tbp.user.id = :userId AND tbp.boss.id = :bossId")
    Optional<TeamBossParticipant> findByUserIdAndBossId(@Param("userId") Long userId, @Param("bossId") Long bossId);
    
    @Query("SELECT tbp FROM TeamBossParticipant tbp WHERE tbp.boss.id = :bossId ORDER BY tbp.damageDealt DESC")
    List<TeamBossParticipant> findByBossIdOrderByDamageDesc(@Param("bossId") Long bossId);
    
    @Query("SELECT SUM(tbp.damageDealt) FROM TeamBossParticipant tbp WHERE tbp.boss.id = :bossId")
    Integer sumBossDamage(@Param("bossId") Long bossId);
    
    @Query("SELECT tbp FROM TeamBossParticipant tbp WHERE tbp.user.id = :userId AND tbp.boss.id = :bossId")
    Optional<TeamBossParticipant> findByUserAndBoss(@Param("userId") Long userId, @Param("bossId") Long bossId);
    
    @Query("SELECT COUNT(tbp) FROM TeamBossParticipant tbp WHERE tbp.boss.id = :bossId AND tbp.damageDealt > :userDamage")
    int countHigherDamage(@Param("bossId") Long bossId, @Param("userDamage") Integer userDamage);
}