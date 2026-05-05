package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class TaskGroupResponse {
    private Long id;
    private String name;
    private String description;
    private String colorCode;
    private Integer tasksCount;
    private LocalDateTime createdAt;
}
