package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class AuctionRequest {
    private Long itemId;
    private Integer startPrice;
    private Integer durationHours;
}