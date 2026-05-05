package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.ReportRequest;
import com.diplom.diplom.dto.response.ReportResponse;
import com.diplom.diplom.entity.*;
import com.diplom.diplom.repository.*;
import com.diplom.diplom.service.GigaChatService;
import com.diplom.diplom.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final UserReportRepository userReportRepository;
    private final TaskRepository taskRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final GigaChatService gigaChatService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    @Transactional
    public ReportResponse generateReport(User user, ReportRequest request) {
        log.info("Generating {} report for user: {}", request.getReportType(), user.getUsername());

        // Определяем период отчета
        LocalDate endDate = request.getEndDate() != null ? request.getEndDate() : LocalDate.now();
        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : calculateStartDate(request.getReportType(), endDate);

        log.info("Report period: {} - {}", startDate, endDate);

        // Собираем статистику
        ReportStatistics stats = collectStatistics(user, startDate, endDate);

        // Формируем промпт для GigaChat
        String prompt = buildPrompt(user, stats, request);

        // Генерируем AI-инсайты
        String aiInsights;
        try {
            aiInsights = gigaChatService.generateReport(prompt);
        } catch (Exception e) {
            log.error("GigaChat error: {}", e.getMessage());
            aiInsights = "Не удалось сгенерировать AI-анализ. Проверьте настройки GigaChat.";
        }

        // Формируем ответ
        String content = buildReportContent(stats, aiInsights, request.getReportFormat());
        String summary = extractSummary(aiInsights);
        String title = generateTitle(request.getReportType(), startDate, endDate);

        // Сохраняем отчет в БД
        UserReport report = new UserReport();
        report.setUser(user);
        report.setTitle(title);
        report.setContent(content);
        report.setSummary(summary);
        log.info("=== BEFORE SAVE - request.getReportType(): '{}' ===", request.getReportType());
        log.info("=== BEFORE SAVE - reportType variable from request: '{}' ===", request.getReportType());
        log.info("=== BEFORE SAVE - will set reportType to: '{}' ===", request.getReportType());
        report.setReportType(request.getReportType());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalTasks(stats.totalTasks);
        report.setCompletedTasks(stats.completedTasks);
        report.setXpGained(stats.xpGained);
        report.setCoinsGained(stats.coinsGained);
        report.setStreakDays(stats.streakDays);
        report.setProductivityScore(stats.productivityScore);
        report.setAiInsights(aiInsights);
        report.setReportFormat(request.getReportFormat());

        userReportRepository.save(report);

        return mapToResponseWithFullStats(report, stats);
    }

    @Override
    public List<ReportResponse> getUserReports(User user) {
        return userReportRepository.findByUserOrderByGeneratedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ReportResponse getReportById(Long reportId, User user) {
        UserReport report = userReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        if (!report.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Report does not belong to user");
        }

        return mapToResponse(report);
    }

    @Override
    public List<ReportResponse> getReportsByType(User user, String reportType) {
        return userReportRepository.findByUserAndReportTypeOrderByGeneratedAtDesc(user, reportType)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private LocalDate calculateStartDate(String reportType, LocalDate endDate) {
        if (reportType == null) {
            return endDate.minusDays(7);
        }
        return switch (reportType.toUpperCase()) {
            case "WEEKLY" -> endDate.minusWeeks(1);
            case "MONTHLY" -> endDate.minusMonths(1);
            default -> endDate.minusDays(7);
        };
    }

    private ReportStatistics collectStatistics(User user, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        // Получем все задачи пользователя
        List<Task> allUserTasks = taskRepository.findByUser(user);
        
        // Задачи за период (завершенные)
        List<Task> tasksInPeriod = taskRepository.findByUserAndCompletedAtBetween(user, start, end);
        
        // ВСЕ задачи пользователя за период (и завершенные, и незавершенные)
        List<Task> allTasksInPeriod = allUserTasks.stream()
                .filter(task -> {
                    if (task.getCompletedAt() != null) {
                        return !task.getCompletedAt().isBefore(start) && task.getCompletedAt().isBefore(end);
                    }
                    // Для незавершенных задач проверяем дату создания
                    return !task.getCreatedAt().isBefore(start) && task.getCreatedAt().isBefore(end);
                })
                .collect(Collectors.toList());

        // Активные задачи (незавершенные)
        List<Task> activeTasks = allUserTasks.stream()
                .filter(task -> !task.getCompleted())
                .collect(Collectors.toList());

        long completedTasks = tasksInPeriod.stream().filter(Task::getCompleted).count();
        long totalTasks = allTasksInPeriod.size(); // Учитываем ВСЕ задачи за период
        long activeTasksCount = activeTasks.size();

        int xpGained = tasksInPeriod.stream()
                .filter(Task::getCompleted)
                .mapToInt(t -> t.getXpReward() != null ? t.getXpReward() : 0)
                .sum();

        int coinsGained = xpGained / 10;

        int streakDays = user.getStreakDays() != null ? user.getStreakDays() : 0;

        double productivityScore = totalTasks > 0 ? (completedTasks * 100.0 / totalTasks) : 0;

        // Собираем информацию о завершенных задачах с названиями и приоритетами
        List<TaskInfo> completedTasksInfo = tasksInPeriod.stream()
                .filter(Task::getCompleted)
                .map(task -> new TaskInfo(
                        task.getTitle(),
                        task.getDescription() != null ? task.getDescription() : "Без описания",
                        task.getPriority() != null ? task.getPriority().name() : "MEDIUM",
                        task.getPriority() != null ? task.getPriority().getDisplayName() : "Средний",
                        task.getCategory() != null ? task.getCategory().getDisplayName() : "Другое",
                        task.getGroup() != null ? task.getGroup().getName() : "Без группы",
                        task.getXpReward(),
                        task.getCompletedAt()
                ))
                .collect(Collectors.toList());

        // Собираем информацию об активных задачах
        List<TaskInfo> activeTasksInfo = activeTasks.stream()
                .map(task -> new TaskInfo(
                        task.getTitle(),
                        task.getDescription() != null ? task.getDescription() : "Без описания",
                        task.getPriority() != null ? task.getPriority().name() : "MEDIUM",
                        task.getPriority() != null ? task.getPriority().getDisplayName() : "Средний",
                        task.getCategory() != null ? task.getCategory().getDisplayName() : "Другое",
                        task.getGroup() != null ? task.getGroup().getName() : "Без группы",
                        task.getXpReward(),
                        null
                ))
                .collect(Collectors.toList());

        // Статистика по приоритетам для завершенных задач
        int criticalCount = (int) tasksInPeriod.stream()
                .filter(Task::getCompleted)
                .filter(t -> t.getPriority() == Task.Priority.CRITICAL)
                .count();
        int highCount = (int) tasksInPeriod.stream()
                .filter(Task::getCompleted)
                .filter(t -> t.getPriority() == Task.Priority.HIGH)
                .count();
        int mediumCount = (int) tasksInPeriod.stream()
                .filter(Task::getCompleted)
                .filter(t -> t.getPriority() == Task.Priority.MEDIUM)
                .count();
        int lowCount = (int) tasksInPeriod.stream()
                .filter(Task::getCompleted)
                .filter(t -> t.getPriority() == Task.Priority.LOW)
                .count();

        // Возвращаем статистику с датами и информацией о задачах
        return new ReportStatistics(
                (int) totalTasks,
                (int) completedTasks,
                (int) activeTasksCount,
                xpGained,
                coinsGained,
                streakDays,
                productivityScore,
                startDate,
                endDate,
                completedTasksInfo,
                activeTasksInfo,
                criticalCount,
                highCount,
                mediumCount,
                lowCount
        );
    }

    private String buildPrompt(User user, ReportStatistics stats, ReportRequest request) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Создай персонализированный подробный отчет о продуктивности");
        prompt.append(" для пользователя ").append(user.getUsername());
        prompt.append(" за период с ").append(stats.startDate.format(DATE_FORMATTER));
        prompt.append(" по ").append(stats.endDate.format(DATE_FORMATTER));
        prompt.append(".\n\n");

        prompt.append("📊 ОБЩАЯ СТАТИСТИКА:\n");
        prompt.append("- Всего задач выполнено: ").append(stats.completedTasks).append("\n");
        prompt.append("- Активных задач сейчас: ").append(stats.activeTasksCount).append("\n");
        prompt.append("- Процент выполнения: ").append(String.format("%.1f", stats.productivityScore)).append("%\n");
        prompt.append("- Заработано XP: ").append(stats.xpGained).append("\n");
        prompt.append("- Заработано монет: ").append(stats.coinsGained).append("\n");
        prompt.append("- Текущая серия дней: ").append(stats.streakDays).append("\n\n");

        prompt.append("📈 РАСПРЕДЕЛЕНИЕ ПО ПРИОРИТЕТАМ (выполненные задачи):\n");
        prompt.append("- Критические: ").append(stats.criticalCount).append("\n");
        prompt.append("- Высокие: ").append(stats.highCount).append("\n");
        prompt.append("- Средние: ").append(stats.mediumCount).append("\n");
        prompt.append("- Низкие: ").append(stats.lowCount).append("\n\n");

        if (!stats.completedTasksInfo.isEmpty()) {
            prompt.append("✅ ВЫПОЛНЕННЫЕ ЗАДАЧИ:\n");
            for (TaskInfo task : stats.completedTasksInfo) {
                prompt.append("  • ").append(task.title);
                if (task.description != null && !task.description.isEmpty()) {
                    prompt.append(" (\"").append(task.description, 0, Math.min(50, task.description.length())).append("...\")");
                }
                prompt.append(" [Приоритет: ").append(task.priorityDisplayName).append("]");
                prompt.append(" (").append(task.category).append(")");
                prompt.append(" Группа: ").append(task.groupName);
                prompt.append(" +").append(task.xpReward).append(" XP\n");
            }
            prompt.append("\n");
        }

        if (!stats.activeTasksInfo.isEmpty()) {
            prompt.append("⏳ АКТИВНЫЕ ЗАДАЧИ (в процессе):\n");
            for (TaskInfo task : stats.activeTasksInfo) {
                prompt.append("  • ").append(task.title);
                if (task.description != null && !task.description.isEmpty()) {
                    prompt.append(" (\"").append(task.description, 0, Math.min(50, task.description.length())).append("...\")");
                }
                prompt.append(" [Приоритет: ").append(task.priorityDisplayName).append("]");
                prompt.append(" (").append(task.category).append(")");
                prompt.append(" Группа: ").append(task.groupName);
                prompt.append(" +").append(task.xpReward).append(" XP\n");
            }
            prompt.append("\n");
        }

        if (request.getIncludeSuggestions() != null && request.getIncludeSuggestions()) {
            prompt.append("🎯 Включи в отчет:\n");
            prompt.append("1. Анализ сильных сторон пользователя\n");
            prompt.append("2. Области для улучшения\n");
            prompt.append("3. Персональные рекомендации на следующий период\n");
            prompt.append("4. Мотивирующий вывод\n");
            prompt.append("5. Советы по приоритизации активных задач\n");
        }

        prompt.append("\nОформи ответ в формате маркдаун, используй заголовки, списки и выделение важного.");
        prompt.append(" Будь конкретным и ссылайся на названия задач из списка выше.");

        return prompt.toString();
    }

    private String buildReportContent(ReportStatistics stats, String aiInsights, String format) {
        StringBuilder content = new StringBuilder();

        content.append("# 📊 Отчет о продуктивности\n\n");
        content.append("## 📈 Ключевые показатели\n\n");
        content.append("| Показатель | Значение |\n");
        content.append("|------------|---------|\n");
        content.append("| Период | ").append(stats.startDate.format(DATE_FORMATTER))
                .append(" - ").append(stats.endDate.format(DATE_FORMATTER)).append(" |\n");
        content.append("| Всего задач выполнено | ").append(stats.completedTasks).append(" |\n");
        content.append("| Активных задач сейчас | ").append(stats.activeTasksCount).append(" |\n");
        content.append("| Процент выполнения | ").append(String.format("%.1f", stats.productivityScore)).append("% |\n");
        content.append("| Заработано XP | ").append(stats.xpGained).append(" |\n");
        content.append("| Заработано монет | ").append(stats.coinsGained).append(" |\n");
        content.append("| Серия дней | ").append(stats.streakDays).append(" |\n\n");

        content.append("## 🎯 Распределение по приоритетам\n\n");
        content.append("- 🔴 Критические: ").append(stats.criticalCount).append("\n");
        content.append("- 🟠 Высокие: ").append(stats.highCount).append("\n");
        content.append("- 🔵 Средние: ").append(stats.mediumCount).append("\n");
        content.append("- ⚪ Низкие: ").append(stats.lowCount).append("\n\n");

        if (!stats.completedTasksInfo.isEmpty()) {
            content.append("## ✅ Выполненные задачи\n\n");
            for (TaskInfo task : stats.completedTasksInfo) {
                content.append("- **").append(task.title).append("** ");
                if (task.description != null && !task.description.isEmpty()) {
                    content.append("*\"").append(task.description, 0, Math.min(100, task.description.length())).append("...\"* ");
                }
                content.append("[").append(task.priorityDisplayName).append("] ");
                content.append("(").append(task.category).append(") ");
                content.append("Группа: ").append(task.groupName).append(" ");
                content.append("+").append(task.xpReward).append(" XP\n");
            }
            content.append("\n");
        }

        if (!stats.activeTasksInfo.isEmpty()) {
            content.append("## ⏳ Активные задачи (в процессе)\n\n");
            for (TaskInfo task : stats.activeTasksInfo) {
                content.append("- **").append(task.title).append("** ");
                if (task.description != null && !task.description.isEmpty()) {
                    content.append("*\"").append(task.description, 0, Math.min(100, task.description.length())).append("...\"* ");
                }
                content.append("[").append(task.priorityDisplayName).append("] ");
                content.append("(").append(task.category).append(") ");
                content.append("Группа: ").append(task.groupName).append(" ");
                content.append("+").append(task.xpReward).append(" XP\n");
            }
            content.append("\n");
        }

        if ("DETAILED".equals(format) || "ANALYTICAL".equals(format)) {
            content.append("## 🤖 AI-анализ\n\n");
            content.append(aiInsights).append("\n\n");
        }

        if ("ANALYTICAL".equals(format)) {
            content.append("## 💡 Рекомендации\n\n");
            content.append(generateRecommendations(stats)).append("\n");
        }

        return content.toString();
    }

    private String generateRecommendations(ReportStatistics stats) {
        StringBuilder rec = new StringBuilder();

        if (stats.productivityScore < 50) {
            rec.append("- 🎯 Попробуй разбивать большие задачи на маленькие\n");
            rec.append("- ⏰ Используй Pomodoro таймер для фокусировки\n");
        } else if (stats.productivityScore < 80) {
            rec.append("- 🌟 Ты на правильном пути! Поставь цель достичь 80% выполнения\n");
            rec.append("- 📅 Планируй задачи заранее, чтобы избежать прокрастинации\n");
        } else {
            rec.append("- 🏆 Отличный результат! Попробуй увеличить сложность задач\n");
            rec.append("- 👥 Поделись своим опытом с друзьями в QuestFlow\n");
        }

        if (stats.streakDays < 7 && stats.streakDays > 0) {
            rec.append("- 🔥 Продолжай ежедневно выполнять задачи, чтобы побить рекорд серии!\n");
        } else if (stats.streakDays >= 7) {
            rec.append("- 🎉 У тебя отличная серия! Не останавливайся!\n");
        }

        // Рекомендации на основе приоритетов
        if (stats.criticalCount > 3) {
            rec.append("- ⚠️ У тебя много критических задач! Попробуй делегировать или упростить некоторые из них\n");
        }
        
        if (stats.activeTasksCount > 10) {
            rec.append("- 📋 У тебя много активных задач. Сфокусируйся на завершении текущих, прежде чем брать новые\n");
        } else if (stats.activeTasksCount > 5) {
            rec.append("- 🎯 Хороший баланс! Продолжай в том же духе\n");
        }

        // Рекомендации на основе категорий
        if (!stats.completedTasksInfo.isEmpty()) {
            long workTasks = stats.completedTasksInfo.stream()
                    .filter(t -> "Работа".equals(t.category)).count();
            long studyTasks = stats.completedTasksInfo.stream()
                    .filter(t -> "Учеба".equals(t.category)).count();
            
            if (workTasks > studyTasks * 2) {
                rec.append("- ⚖️ Похоже, ты много времени уделяешь работе. Не забывай об учебе и отдыхе!\n");
            } else if (studyTasks > workTasks * 2) {
                rec.append("- 📚 Отличная работа над учебными задачами!\n");
            }
        }

        return rec.toString();
    }

    private String extractSummary(String aiInsights) {
        if (aiInsights == null || aiInsights.length() <= 200) {
            return aiInsights;
        }
        return aiInsights.substring(0, Math.min(200, aiInsights.length())) + "...";
    }

    private String generateTitle(String reportType, LocalDate startDate, LocalDate endDate) {
        String periodStr = startDate.format(DATE_FORMATTER) + " - " + endDate.format(DATE_FORMATTER);
        if (reportType == null) {
            return "Отчет о продуктивности " + periodStr;
        }
        return switch (reportType.toUpperCase()) {
            case "WEEKLY" -> "Недельный отчет " + periodStr;
            case "MONTHLY" -> "Месячный отчет " + periodStr;
            default -> "Отчет о продуктивности " + periodStr;
        };
    }

    private ReportResponse mapToResponse(UserReport report) {
        // Получаем расширенную статистику из сохраненных данных
        // Для обратной совместимости создаем пустые списки если данные отсутствуют
        List<ReportResponse.TaskInfoDTO> completedTasksDTO = new java.util.ArrayList<>();
        List<ReportResponse.TaskInfoDTO> activeTasksDTO = new java.util.ArrayList<>();
        
        return ReportResponse.builder()
                .id(report.getId())
                .title(report.getTitle())
                .content(report.getContent())
                .summary(report.getSummary())
                .reportType(report.getReportType())
                .startDate(report.getStartDate())
                .endDate(report.getEndDate())
                .totalTasks(report.getTotalTasks())
                .completedTasks(report.getCompletedTasks())
                .activeTasksCount(0) // Для сохраненных отчетов не доступно
                .xpGained(report.getXpGained())
                .coinsGained(report.getCoinsGained())
                .streakDays(report.getStreakDays())
                .productivityScore(report.getProductivityScore())
                .aiInsights(report.getAiInsights())
                .generatedAt(report.getGeneratedAt())
                .criticalTasksCount(null) // Для сохраненных отчетов не доступно
                .highPriorityTasksCount(null)
                .mediumPriorityTasksCount(null)
                .lowPriorityTasksCount(null)
                .completedTasksList(completedTasksDTO)
                .activeTasksList(activeTasksDTO)
                .build();
    }

    private ReportResponse mapToResponseWithFullStats(UserReport report, ReportStatistics stats) {
        // Преобразуем информацию о завершенных задачах
        List<ReportResponse.TaskInfoDTO> completedTasksDTO = stats.completedTasksInfo.stream()
                .map(task -> ReportResponse.TaskInfoDTO.builder()
                        .title(task.title)
                        .description(task.description)
                        .priority(task.priority)
                        .priorityDisplayName(task.priorityDisplayName)
                        .category(task.category)
                        .groupName(task.groupName)
                        .xpReward(task.xpReward)
                        .completedAt(task.completedAt)
                        .build())
                .collect(Collectors.toList());

        // Преобразуем информацию об активных задачах
        List<ReportResponse.TaskInfoDTO> activeTasksDTO = stats.activeTasksInfo.stream()
                .map(task -> ReportResponse.TaskInfoDTO.builder()
                        .title(task.title)
                        .description(task.description)
                        .priority(task.priority)
                        .priorityDisplayName(task.priorityDisplayName)
                        .category(task.category)
                        .groupName(task.groupName)
                        .xpReward(task.xpReward)
                        .completedAt(task.completedAt)
                        .build())
                .collect(Collectors.toList());

        return ReportResponse.builder()
                .id(report.getId())
                .title(report.getTitle())
                .content(report.getContent())
                .summary(report.getSummary())
                .reportType(report.getReportType())
                .startDate(report.getStartDate())
                .endDate(report.getEndDate())
                .totalTasks(stats.totalTasks)
                .completedTasks(stats.completedTasks)
                .activeTasksCount(stats.activeTasksCount)
                .xpGained(stats.xpGained)
                .coinsGained(stats.coinsGained)
                .streakDays(stats.streakDays)
                .productivityScore(stats.productivityScore)
                .aiInsights(report.getAiInsights())
                .generatedAt(report.getGeneratedAt())
                .criticalTasksCount(stats.criticalCount)
                .highPriorityTasksCount(stats.highCount)
                .mediumPriorityTasksCount(stats.mediumCount)
                .lowPriorityTasksCount(stats.lowCount)
                .completedTasksList(completedTasksDTO)
                .activeTasksList(activeTasksDTO)
                .build();
    }

    @lombok.Value
    private static class ReportStatistics {
        int totalTasks;
        int completedTasks;
        int activeTasksCount;
        int xpGained;
        int coinsGained;
        int streakDays;
        double productivityScore;
        LocalDate startDate;
        LocalDate endDate;
        List<TaskInfo> completedTasksInfo;
        List<TaskInfo> activeTasksInfo;
        int criticalCount;
        int highCount;
        int mediumCount;
        int lowCount;

        ReportStatistics(int totalTasks, int completedTasks, int activeTasksCount,
                         int xpGained, int coinsGained, int streakDays, double productivityScore,
                         LocalDate startDate, LocalDate endDate,
                         List<TaskInfo> completedTasksInfo, List<TaskInfo> activeTasksInfo,
                         int criticalCount, int highCount, int mediumCount, int lowCount) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.activeTasksCount = activeTasksCount;
            this.xpGained = xpGained;
            this.coinsGained = coinsGained;
            this.streakDays = streakDays;
            this.productivityScore = productivityScore;
            this.startDate = startDate;
            this.endDate = endDate;
            this.completedTasksInfo = completedTasksInfo;
            this.activeTasksInfo = activeTasksInfo;
            this.criticalCount = criticalCount;
            this.highCount = highCount;
            this.mediumCount = mediumCount;
            this.lowCount = lowCount;
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    private static class TaskInfo {
        private String title;
        private String description;
        private String priority;
        private String priorityDisplayName;
        private String category;
        private String groupName;
        private Integer xpReward;
        private LocalDateTime completedAt;
    }
}