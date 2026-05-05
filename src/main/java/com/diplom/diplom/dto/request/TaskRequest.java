package com.diplom.diplom.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskRequest {
    private String title;
    private String description;
    private String priority; // LOW, MEDIUM, HIGH, CRITICAL
    private String category; // WORK, STUDY, HEALTH, etc.
    private LocalDate dueDate;
    private Integer coinReward;
    private Integer estimatedMinutes;
    private List<String> tags;
    private String recurrenceType; // DAILY, WEEKLY, MONTHLY
    private Integer recurrenceValue;
    private Long parentTaskId;
    @JsonProperty("groupId")
    private Long groupId;
}
