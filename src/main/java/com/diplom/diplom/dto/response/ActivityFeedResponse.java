package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ActivityFeedResponse {
    private Long id;
    private String username;
    private String avatarType;
    private String activityType;
    private String message;
    private LocalDateTime createdAt;
}