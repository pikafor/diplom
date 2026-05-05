package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.TeamBossResponse;
import com.diplom.diplom.entity.TeamBoss;
import com.diplom.diplom.entity.User;

public interface TeamBossService {
    
    TeamBossResponse createTeamBoss(String name, String description, String iconUrl, 
                                  int maxHealth, int level, int stage, int totalStages);
    
    TeamBossResponse getActiveBoss();
    
    TeamBossResponse attackBoss(User user, int damage);
    
    TeamBossResponse completeBoss(User user);
    
    TeamBossResponse getNextBossStage();
    
    TeamBossResponse getBossStatus(Long bossId);
    
    // Внутренние методы
    TeamBoss findBossById(Long bossId);
}