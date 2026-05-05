package com.diplom.diplom.service.impl;

import com.diplom.diplom.config.GigaChatProperties;
import com.diplom.diplom.dto.gigachat.GigaChatRequest;
import com.diplom.diplom.dto.gigachat.GigaChatResponse;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.GigaChatService;
import com.diplom.diplom.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GigaChatServiceImpl implements GigaChatService {

    private final GigaChatProperties config;
    private final ObjectMapper objectMapper;
    private final TaskService taskService;

    private String cachedToken;
    private long tokenExpiresAt;

    private HttpClient createHttpClient() {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{
                    new X509TrustManager() {
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {
                        }

                        public void checkServerTrusted(X509Certificate[] chain, String authType) {
                        }

                        public X509Certificate[] getAcceptedIssuers() {
                            return new X509Certificate[0];
                        }
                    }
            }, new java.security.SecureRandom());

            return HttpClient.newBuilder()
                    .sslContext(sslContext)
                    .connectTimeout(Duration.ofSeconds(config.getTimeout() / 1000))
                    .build();
        } catch (Exception e) {
            log.error("Failed to create SSL context", e);
            return HttpClient.newHttpClient();
        }
    }

    @Override
    public synchronized String getAccessToken() {
        log.info("Getting GigaChat token...");

        if (cachedToken != null && tokenExpiresAt > System.currentTimeMillis() + 300000) {
            log.info("Using cached token, expires at: {}", new java.util.Date(tokenExpiresAt));
            return cachedToken;
        }

        try {
            if (config.getClientId() == null || config.getClientId().isEmpty()) {
                log.error("GigaChat client ID is not configured!");
                throw new RuntimeException("GigaChat client ID is not configured. Check application.properties");
            }

            String authString = config.getClientId() + ":" + config.getClientSecret();
            String encodedAuth = Base64.getEncoder().encodeToString(authString.getBytes());
            String rqUid = UUID.randomUUID().toString();

            log.info("Auth URL: {}", config.getAuthUrl());
            log.info("Client ID: {}", config.getClientId());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(config.getAuthUrl()))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Authorization", "Basic " + encodedAuth)
                    .header("RqUID", rqUid)
                    .POST(HttpRequest.BodyPublishers.ofString("scope=GIGACHAT_API_PERS"))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpClient client = createHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            log.info("Token response status: {}", response.statusCode());
            log.info("Token response body: {}", response.body());

            if (response.statusCode() != 200) {
                log.error("Failed to get token. Status: {}, Body: {}", response.statusCode(), response.body());
                throw new RuntimeException("Failed to get GigaChat token: " + response.statusCode() + " - " + response.body());
            }

            var json = objectMapper.readTree(response.body());

            // Проверяем наличие поля access_token
            if (!json.has("access_token")) {
                log.error("Response missing 'access_token' field. Full response: {}", response.body());
                throw new RuntimeException("Invalid response from GigaChat: missing access_token");
            }

            cachedToken = json.get("access_token").asText();

            // Проверяем наличие поля expires_in
            int expiresIn = 1800; // значение по умолчанию 30 минут
            if (json.has("expires_in")) {
                expiresIn = json.get("expires_in").asInt();
            } else {
                log.warn("Response missing 'expires_in' field, using default 1800 seconds");
            }

            tokenExpiresAt = System.currentTimeMillis() + (expiresIn * 1000L);

            log.info("✅ GigaChat token obtained successfully, expires in {} seconds", expiresIn);
            return cachedToken;

        } catch (Exception e) {
            log.error("❌ Error getting GigaChat token", e);
            throw new RuntimeException("Failed to obtain GigaChat token: " + e.getMessage(), e);
        }
    }

    @Override
    public GigaChatResponse sendMessage(GigaChatRequest request) {
        try {
            String token = getAccessToken();

            String requestBody = objectMapper.writeValueAsString(request);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(config.getApiUrl() + "/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + token)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(config.getTimeout() / 1000))
                    .build();

            HttpClient client = createHttpClient();
            HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            log.info("GigaChat response status: {}", response.statusCode());

            if (response.statusCode() != 200) {
                log.error("GigaChat API error: {} - {}", response.statusCode(), response.body());
                throw new RuntimeException("GigaChat API error: " + response.statusCode());
            }

            return objectMapper.readValue(response.body(), GigaChatResponse.class);

        } catch (Exception e) {
            log.error("Error sending message to GigaChat", e);
            throw new RuntimeException("Failed to send message to GigaChat", e);
        }
    }

    @Override
    public String generateReport(String prompt) {
        return generateResponse(prompt);
    }

    /**
     * Унифицированный метод для генерации ответов от GigaChat
     */
    private String generateResponse(String prompt) {
        try {
            GigaChatRequest request = GigaChatRequest.builder()
                    .model(config.getModel())
                    .temperature(config.getTemperature())
                    .maxTokens(config.getMaxTokens())
                    .stream(false)
                    .messages(List.of(
                            GigaChatRequest.Message.builder()
                                    .role("system")
                                    .content("Ты — персональный аналитик продуктивности. Отвечай на русском языке, структурированно, используй маркдаун для форматирования. Будь дружелюбным и мотивирующим.")
                                    .build(),
                            GigaChatRequest.Message.builder()
                                    .role("user")
                                    .content(prompt)
                                    .build()
                    ))
                    .build();

            GigaChatResponse response = sendMessage(request);

            if (response.getChoices() != null && !response.getChoices().isEmpty()) {
                return response.getChoices().get(0).getMessage().getContent();
            }

            return "Не удалось сгенерировать ответ. Попробуйте позже.";
        } catch (Exception e) {
            log.error("Error generating response", e);
            return "Произошла ошибка при генерации ответа. Попробуйте позже.";
        }
    }

    @Override
    public String generateTaskSchedule(User user, List<Task> tasks, String dateRange) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Проанализируй задачи пользователя и предложи оптимальное расписание на период ").append(dateRange).append(".\n");
        prompt.append("Пользователь: ").append(user.getUsername()).append("\n");
        prompt.append("Сейчас нет необходимости учитывать рабочие часы или временные ограничения.\n\n");

        // Добавляем информацию о задачах
        prompt.append("📋 СПИСОК ЗАДАЧ:\n");
        for (Task task : tasks) {
            prompt.append("- ").append(task.getTitle());
            if (task.getPriority() != null) {
                prompt.append(" [Приоритет: ").append(task.getPriority().getDisplayName()).append("]");
            }
            if (task.getCategory() != null) {
                prompt.append(" (Категория: ").append(task.getCategory().getDisplayName()).append(")");
            }
            if (task.getXpReward() != null) {
                prompt.append(" +").append(task.getXpReward()).append(" XP");
            }
            prompt.append("\n");
        }

        // Получаем дополнительную статистику через TaskService
        Map<String, Integer> taskStats = taskService.getTaskStatistics(user);
        
        // Добавляем историю продуктивности
        prompt.append("\n📊 ИСТОРИЯ ПРОДУКТИВНОСТИ:\n");
        prompt.append("- Текущая серия дней: ").append(user.getStreakDays() != null ? user.getStreakDays() : 0).append("\n");
        prompt.append("- Всего выполнено задач: ").append(taskStats.getOrDefault("completed", 0)).append("\n");
        prompt.append("- Заработано XP: ").append(user.getTotalXp() != null ? user.getTotalXp() : 0).append("\n");

        // Инструкции для ИИ
        prompt.append("\n🎯 ИНСТРУКЦИИ:\n");
        prompt.append("1. Распредели задачи по дням в указанном периоде\n");
        prompt.append("2. Учитывай приоритеты задач при распределении\n");
        prompt.append("3. Не перегружай один день слишком большим количеством задач\n");
        prompt.append("4. Предложи сбалансированное расписание с учетом сложности задач\n");
        prompt.append("5. Форматируй ответ в виде маркдаун списка с днями и задачами\n");
        prompt.append("6. Будь мотивирующим и дружелюбным в тоне\n");

        return generateResponse(prompt.toString());
    }

    @Override
    public String predictBurnoutRisk(User user) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Проанализируй риск выгорания пользователя на основе его загруженности.\n");
        prompt.append("Пользователь: ").append(user.getUsername()).append("\n\n");
        
        // Получаем статистику через TaskService
        Map<String, Integer> taskStats = taskService.getTaskStatistics(user);
        
        // Добавляем информацию о текущих задачах
        prompt.append("📋 ТЕКУЩИЕ ЗАДАЧИ:\n");
        prompt.append("- Активные задачи: ").append(taskStats.getOrDefault("active", 0)).append("\n");
        prompt.append("- Просроченные задачи: ").append(taskStats.getOrDefault("overdue", 0)).append("\n");
        prompt.append("- Задачи высокого приоритета: ").append(taskStats.getOrDefault("high", 0) + taskStats.getOrDefault("critical", 0)).append("\n\n");
        
        // Добавляем историю продуктивности
        prompt.append("📊 ИСТОРИЯ ПРОДУКТИВНОСТИ:\n");
        prompt.append("- Текущая серия дней: ").append(user.getStreakDays() != null ? user.getStreakDays() : 0).append("\n");
        prompt.append("- Всего выполнено задач: ").append(taskStats.getOrDefault("completed", 0)).append("\n");
        prompt.append("- Заработано XP: ").append(user.getTotalXp() != null ? user.getTotalXp() : 0).append("\n\n");
        
        // Инструкции для ИИ
        prompt.append("🎯 ИНСТРУКЦИИ:\n");
        prompt.append("1. Оцени риск выгорания по шкале от 1 до 10\n");
        prompt.append("2. Объясни причины риска выгорания\n");
        prompt.append("3. Дай конкретные рекомендации по снижению риска\n");
        prompt.append("4. Форматируй ответ в виде маркдаун с заголовками и списками\n");
        prompt.append("5. Будь предупредительным и поддерживающим в тоне\n");
        
        return generateResponse(prompt.toString());
    }

    @Override
    public String splitTaskIntoSubtasks(String taskTitle, String taskDescription, int complexity) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Разбей крупную задачу на подзадачи.\n");
        prompt.append("Задача: ").append(taskTitle).append("\n\n");

        // Добавляем описание задачи
        if (taskDescription != null && !taskDescription.isEmpty()) {
            prompt.append("Описание: ").append(taskDescription).append("\n\n");
        }

        // Добавляем информацию о сложности
        prompt.append("📊 СЛОЖНОСТЬ ЗАДАЧИ: ");
        switch (complexity) {
            case 1:
                prompt.append("Низкая (1-3 подзадачи)\n\n");
                break;
            case 2:
                prompt.append("Средняя (3-5 подзадач)\n\n");
                break;
            case 3:
                prompt.append("Высокая (5-8 подзадач)\n\n");
                break;
            default:
                prompt.append("Средняя (3-5 подзадач)\n\n");
                break;
        }

        // Инструкции для ИИ
        prompt.append("🎯 ИНСТРУКЦИИ:\n");
        prompt.append("1. Разбей задачу на логические подзадачи\n");
        prompt.append("2. Количество подзадач должно соответствовать указанной сложности\n");
        prompt.append("3. Каждая подзадача должна быть конкретной и выполнимой\n");
        prompt.append("4. Укажи примерное время выполнения для каждой подзадачи\n");
        prompt.append("5. Форматируй ответ в виде маркдаун списка\n");
        prompt.append("6. Будь практичным и реалистичным в оценках\n");

        return generateResponse(prompt.toString());
    }

    @Override
    public String processVoiceCommand(String voiceText) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Проанализируй голосовую команду и преобразуй её в задачу.\n");
        prompt.append("Голосовой ввод: ").append(voiceText).append("\n\n");

        // Инструкции для ИИ
        prompt.append("🎯 ИНСТРУКЦИИ:\n");
        prompt.append("1. Определи суть задачи из голосовой команды\n");
        prompt.append("2. Предложи название задачи\n");
        prompt.append("3. Сформируй краткое описание задачи\n");
        prompt.append("4. Определи подходящий приоритет (низкий, средний, высокий, критический)\n");
        prompt.append("5. Предложи подходящую категорию (работа, учеба, здоровье, фитнес, личное)\n");
        prompt.append("6. Форматируй ответ в виде JSON объекта с полями: title, description, priority, category\n");
        prompt.append("7. Будь точным и конкретным в определении параметров задачи\n");

        return generateResponse(prompt.toString());
    }
}