package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.GuildResponse;
import com.diplom.diplom.entity.Guild;
import com.diplom.diplom.entity.GuildMember;
import com.diplom.diplom.entity.User;

import java.util.List;

public interface GuildService {
    
    GuildResponse createGuild(User user, String name, String description, String iconUrl);
    
    GuildResponse joinGuild(User user, Long guildId);
    
    GuildResponse leaveGuild(User user, Long guildId);
    
    GuildResponse getGuildDetails(Long guildId);
    
    List<GuildResponse> getGuildsByMember(User user);
    
    List<GuildResponse> searchGuilds(String name);
    
    GuildResponse updateMemberRole(User currentUser, Long guildId, Long memberId, GuildMember.Role newRole);
    
    void deleteGuild(User leader, Long guildId);
    
    // Внутренние методы
    Guild findGuildById(Long guildId);
    
    GuildMember findMemberById(Long memberId);
}