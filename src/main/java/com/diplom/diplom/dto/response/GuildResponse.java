package com.diplom.diplom.dto.response;

import com.diplom.diplom.entity.GuildMember;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GuildResponse {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private Integer level;
    private Integer currentXp;
    private Integer totalXp;
    private Integer memberCount;
    private Integer maxMembers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserProfileResponse leader;
}