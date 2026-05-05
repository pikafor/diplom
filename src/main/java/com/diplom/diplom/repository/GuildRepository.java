package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Guild;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuildRepository extends JpaRepository<Guild, Long> {
    
    Optional<Guild> findByName(String name);
    
    List<Guild> findByLeaderId(Long leaderId);
    
    List<Guild> findByMemberCountLessThanOrderByMemberCountDesc(int maxMembers);
    
    @Query("SELECT g FROM Guild g JOIN g.members gm WHERE gm.user.id = :userId")
    List<Guild> findByMemberUserId(@Param("userId") Long userId);
    
    @Query("SELECT g FROM Guild g ORDER BY g.totalXp DESC")
    List<Guild> findTop10ByOrderByTotalXpDesc();
    
    List<Guild> findByNameContainingIgnoreCase(String name);
}