package com.diplom.diplom.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PvpRankResponse {
    private Integer rank;
    private Long totalParticipants;
    private Integer score;
    private Long competitionId;
    private UserProfileResponse user;
}