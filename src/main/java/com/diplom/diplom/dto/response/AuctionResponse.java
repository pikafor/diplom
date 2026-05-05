package com.diplom.diplom.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuctionResponse {
    private Long id;
    private Long itemId;
    private Long ownerId;
    private String ownerUsername;
    private Integer startPrice;
    private Integer currentPrice;
    private Long bidderId;
    private String bidderUsername;
    private LocalDateTime endTime;
    private String status;
    private LocalDateTime createdAt;
    private Integer timeLeftHours;
}