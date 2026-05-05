package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.GuildResponse;
import com.diplom.diplom.entity.GuildMember;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.service.GuildService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guilds")
@RequiredArgsConstructor
public class GuildController {

    private final GuildService guildService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<GuildResponse> createGuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String iconUrl) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = guildService.createGuild(user, name, description, iconUrl);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{guildId}/join")
    public ResponseEntity<GuildResponse> joinGuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long guildId) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = guildService.joinGuild(user, guildId);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{guildId}/leave")
    public ResponseEntity<GuildResponse> leaveGuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long guildId) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = guildService.leaveGuild(user, guildId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{guildId}")
    public ResponseEntity<GuildResponse> getGuildDetails(
            @PathVariable Long guildId) {
        
        var response = guildService.getGuildDetails(guildId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<GuildResponse>> getMyGuilds(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var responses = guildService.getGuildsByMember(user);
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/search")
    public ResponseEntity<List<GuildResponse>> searchGuilds(
            @RequestParam String name) {
        
        var responses = guildService.searchGuilds(name);
        
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{guildId}/members/{memberId}/role")
    public ResponseEntity<GuildResponse> updateMemberRole(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long guildId,
            @PathVariable Long memberId,
            @RequestParam GuildMember.Role role) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        var response = guildService.updateMemberRole(user, guildId, memberId, role);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{guildId}")
    public ResponseEntity<Void> deleteGuild(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long guildId) {
        
        var user = userService.findByUsername(userDetails.getUsername());
        guildService.deleteGuild(user, guildId);
        
        return ResponseEntity.noContent().build();
    }
}