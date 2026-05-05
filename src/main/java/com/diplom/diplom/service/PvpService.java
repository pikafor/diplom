package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.PvpCompetitionResponse;
import com.diplom.diplom.dto.response.PvpLeaderboardResponse;
import com.diplom.diplom.dto.response.PvpRankResponse;
import com.diplom.diplom.entity.PvpCompetition;
import com.diplom.diplom.entity.User;

import java.time.LocalDateTime;
import java.util.List;

public interface PvpService {
    
    PvpCompetitionResponse createCompetition(PvpCompetition.CompetitionType type, PvpCompetition.Period period);
    
    PvpCompetitionResponse getCompetitionDetails(Long competitionId);
    
    PvpCompetitionResponse getCurrentCompetition(PvpCompetition.CompetitionType type);
    
    PvpCompetitionResponse joinCompetition(User user, Long competitionId);
    
    PvpRankResponse getUserRank(User user, Long competitionId);
    
    PvpLeaderboardResponse getLeaderboard(Long competitionId, int page, int size);
    
    List<PvpCompetitionResponse> getCurrentCompetitions();
    
    List<PvpCompetitionResponse> getUpcomingCompetitions(LocalDateTime date);
    
    void updateParticipantScore(User user, PvpCompetition.CompetitionType type, int points);
    
    // Внутренние методы
    PvpCompetition findCompetitionById(Long competitionId);
}