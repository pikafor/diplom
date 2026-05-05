package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class BidRequest {
    private Long auctionId;
    private Integer bidAmount;
}