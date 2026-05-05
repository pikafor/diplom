package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class CompleteHabitRequest {
    private Long habitId;
    private Integer count = 1;
}