package com.diplom.diplom.dto.gigachat;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class GigaChatRequest {
    private String model;
    private List<Message> messages;
    private Double temperature;
    private Integer maxTokens;
    private Boolean stream;

    @Data
    @Builder
    public static class Message {
        private String role;
        private String content;
    }
}