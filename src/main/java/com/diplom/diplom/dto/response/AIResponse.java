package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AIResponse {
    private boolean success;
    private Object data;
    private String error;
}