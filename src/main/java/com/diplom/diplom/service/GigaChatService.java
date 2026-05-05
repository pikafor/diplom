package com.diplom.diplom.service;

import com.diplom.diplom.dto.gigachat.GigaChatRequest;
import com.diplom.diplom.dto.gigachat.GigaChatResponse;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.User;
import java.util.List;

public interface GigaChatService {

    String getAccessToken();

    GigaChatResponse sendMessage(GigaChatRequest request);

    String generateReport(String prompt);

    /**
     * Генерирует расписание задач на основе продуктивности пользователя
     */
    String generateTaskSchedule(User user, List<Task> tasks, String dateRange);

    /**
     * Прогнозирует риск выгорания на основе загруженности пользователя
     */
    String predictBurnoutRisk(User user);

    /**
     * Разбивает крупную задачу на подзадачи
     */
    String splitTaskIntoSubtasks(String taskTitle, String taskDescription, int complexity);

    /**
     * Обрабатывает голосовую команду и преобразует в задачу
     */
    String processVoiceCommand(String voiceText);
}