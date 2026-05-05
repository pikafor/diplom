package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class PetInteractionRequest {
    private String action; // FEED, PLAY, PET, WALK
}