package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.AuctionRequest;
import com.diplom.diplom.dto.request.BidRequest;
import com.diplom.diplom.dto.response.AuctionResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.AuctionService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auction")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;
    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<AuctionResponse> createAuction(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AuctionRequest request) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        AuctionResponse response = auctionService.createAuction(user, request.getItemId(), 
            request.getStartPrice(), request.getDurationHours());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bid")
    public ResponseEntity<AuctionResponse> placeBid(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody BidRequest request) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        AuctionResponse response = auctionService.placeBid(user, request.getAuctionId(), 
            request.getBidAmount());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{auctionId}/close")
    public ResponseEntity<AuctionResponse> closeAuction(
            @PathVariable Long auctionId) {
        
        AuctionResponse response = auctionService.closeAuction(auctionId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<List<AuctionResponse>> getActiveAuctions(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        
        List<AuctionResponse> responses = auctionService.getActiveAuctions(page, size);
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/my/{type}")
    public ResponseEntity<List<AuctionResponse>> getUserAuctions(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String type) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        List<AuctionResponse> responses = auctionService.getUserAuctions(user, type);
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/search")
    public ResponseEntity<List<AuctionResponse>> searchAuctions(
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice) {
        
        List<AuctionResponse> responses = auctionService.searchAuctions(itemName, minPrice, maxPrice);
        
        return ResponseEntity.ok(responses);
    }
}