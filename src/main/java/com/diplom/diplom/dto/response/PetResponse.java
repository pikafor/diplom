package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PetResponse {
    private String petType;
    private String petName;
    private Integer happiness;
    private Integer energy;
    private Integer level;
    private Integer xp;
    private Integer nextLevelXp;
    private String accessories;
    private Boolean needsAttention;
}