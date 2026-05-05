package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.AuctionResponse;
import com.diplom.diplom.entity.Auction;
import com.diplom.diplom.entity.User;

import java.util.List;

public interface AuctionService {
    
    AuctionResponse createAuction(User seller, Long itemId, Integer startPrice, Integer durationHours);
    
    AuctionResponse placeBid(User bidder, Long auctionId, Integer bidAmount);
    
    AuctionResponse closeAuction(Long auctionId);
    
    List<AuctionResponse> getActiveAuctions(Integer page, Integer size);
    
    List<AuctionResponse> getUserAuctions(User user, String type);
    
    List<AuctionResponse> searchAuctions(String itemName, Integer minPrice, Integer maxPrice);
}