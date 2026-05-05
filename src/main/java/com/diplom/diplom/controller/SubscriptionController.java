package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.SubscriptionRequest;
import com.diplom.diplom.dto.response.SubscriptionResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.SubscriptionService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final UserService userService;

    @PostMapping("/activate")
    public ResponseEntity<SubscriptionResponse> subscribe(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody SubscriptionRequest request) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        SubscriptionResponse response = subscriptionService.subscribe(user, 
            request.getType(), request.getAutoRenew());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<SubscriptionResponse> getSubscriptionStatus(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        SubscriptionResponse response = subscriptionService.getSubscriptionStatus(user);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/renew")
    public ResponseEntity<SubscriptionResponse> renewSubscription(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        SubscriptionResponse response = subscriptionService.renewSubscription(user);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel")
    public ResponseEntity<Void> cancelSubscription(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        subscriptionService.cancelSubscription(user);
        
        return ResponseEntity.noContent().build();
    }
}