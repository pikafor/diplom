package com.diplom.diplom.repository;

import com.diplom.diplom.entity.GuildMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuildMemberRepository extends JpaRepository<GuildMember, Long> {
    
    @Query("SELECT gm FROM GuildMember gm WHERE gm.user.id = :userId AND gm.guild.id = :guildId")
    Optional<GuildMember> findByUserIdAndGuildId(@Param("userId") Long userId, @Param("guildId") Long guildId);
    
    List<GuildMember> findByGuildIdOrderByRoleDesc(Long guildId);
    
    List<GuildMember> findByGuildIdAndRole(Long guildId, GuildMember.Role role);
    
    @Query("SELECT gm FROM GuildMember gm WHERE gm.user.id = :userId")
    List<GuildMember> findByUserId(@Param("userId") Long userId);
    
    long countByGuildId(Long guildId);
    
    void deleteByGuildId(Long guildId);
}