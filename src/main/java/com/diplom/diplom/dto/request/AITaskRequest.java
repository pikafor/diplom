package com.diplom.diplom.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AITaskRequest {
    
    // Для генерации расписания
    private String dateRange;
    
    // Для разбиения задачи
    private String taskTitle;
    private String taskDescription;
    private Integer complexity; // 1-3: низкая-высокая сложность
    
    // Для голосовых команд
    private String voiceCommand;
    
    // Общие поля
    private Long taskId;
}