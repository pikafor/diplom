    package com.diplom.diplom.dto.gigachat;
    
    import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import com.fasterxml.jackson.annotation.JsonProperty;
    import lombok.Data;
    import java.util.List;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)  // Добавьте эту аннотацию на уровень класса
    public class GigaChatResponse {
        private List<Choice> choices;
        private Usage usage;
        private String object;
        private Long created;
        private String model;
    
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Choice {
            private Message message;
    
            @JsonProperty("finish_reason")
            private String finishReason;
    
            private Integer index;
        }
    
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Message {
            private String role;
            private String content;
        }
    
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Usage {
            @JsonProperty("prompt_tokens")
            private Integer promptTokens;
    
            @JsonProperty("completion_tokens")
            private Integer completionTokens;
    
            @JsonProperty("total_tokens")
            private Integer totalTokens;
        }
    }