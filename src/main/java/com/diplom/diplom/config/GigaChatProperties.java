package com.diplom.diplom.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
@Slf4j
public class GigaChatProperties {

    @Value("${gigachat.client.id:}")
    private String clientId;

    @Value("${gigachat.client.secret:}")
    private String clientSecret;

    @Value("${gigachat.api.url:https://gigachat.devices.sberbank.ru/api/v1}")
    private String apiUrl;

    @Value("${gigachat.auth.url:https://ngw.devices.sberbank.ru:9443/api/v2/oauth}")
    private String authUrl;

    @Value("${gigachat.model:GigaChat:latest}")
    private String model;

    @Value("${gigachat.temperature:0.7}")
    private Double temperature;

    @Value("${gigachat.max-tokens:2000}")
    private Integer maxTokens;

    @Value("${gigachat.timeout:30000}")
    private Integer timeout;

    @PostConstruct
    public void init() {
        log.info("=== GigaChat Configuration ===");
        log.info("Client ID: {}", clientId != null ? clientId.substring(0, Math.min(8, clientId.length())) + "..." : "NULL");
        log.info("Client Secret: {}", clientSecret != null ? "***" : "NULL");
        log.info("Auth URL: {}", authUrl);
        log.info("API URL: {}", apiUrl);
        log.info("Model: {}", model);
        log.info("Temperature: {}", temperature);
        log.info("==============================");
    }
}