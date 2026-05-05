package com.diplom.diplom.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Configuration
@ConfigurationProperties(prefix = "gigachat")
@Data
@Slf4j
public class GigaChatConfig {
    private String clientId;
    private String clientSecret;
    private String apiUrl;
    private String authUrl;
    private String model;
    private Double temperature;
    private Integer maxTokens;
    private Integer timeout;
}