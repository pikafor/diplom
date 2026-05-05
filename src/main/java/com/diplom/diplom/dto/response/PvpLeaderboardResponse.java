package com.diplom.diplom.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PvpLeaderboardResponse {
    private Long competitionId;
    private List<PvpRankResponse> rankings;
    private Long totalParticipants;
    private Integer page;
    private Integer size;
    private Integer totalPages;
}