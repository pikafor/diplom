package com.diplom.diplom.dto.response;

import com.diplom.diplom.entity.PvpCompetition;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PvpCompetitionResponse {
    private Long id;
    private String title;
    private PvpCompetition.CompetitionType type;
    private PvpCompetition.Period period;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long participantsCount;
}