package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.ActivityFeedResponse;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.service.SocialFeedService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/social/feed")
@RequiredArgsConstructor
public class SocialFeedController {

    private final SocialFeedService socialFeedService;
    private final UserService userService;

    @GetMapping("/{feedId}")
    public ResponseEntity<ActivityFeedResponse> getFeedEntry(
            @PathVariable Long feedId) {
        
        var response = socialFeedService.getFeedEntry(feedId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ActivityFeedResponse>> getUserFeed(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        var responses = socialFeedService.getUserFeed(userId, page, size);
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/friends")
    public ResponseEntity<List<ActivityFeedResponse>> getFriendsFeed(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var responses = socialFeedService.getFriendsFeed(user, page, size);
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/guild/{guildId}")
    public ResponseEntity<List<ActivityFeedResponse>> getGuildFeed(
            @PathVariable Long guildId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        var responses = socialFeedService.getGuildFeed(guildId, page, size);
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/global")
    public ResponseEntity<List<ActivityFeedResponse>> getGlobalFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        var responses = socialFeedService.getGlobalFeed(page, size);
        
        return ResponseEntity.ok(responses);
    }
}