package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class StartPomodoroRequest {
    private Long taskId; // опционально
    private Integer durationMinutes = 25;
}