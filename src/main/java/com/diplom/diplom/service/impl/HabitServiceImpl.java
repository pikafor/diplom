package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.CreateHabitRequest;
import com.diplom.diplom.dto.response.HabitResponse;
import com.diplom.diplom.entity.Habit;
import com.diplom.diplom.entity.HabitCompletion;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.repository.HabitCompletionRepository;
import com.diplom.diplom.repository.HabitRepository;
import com.diplom.diplom.service.GamificationService;
import com.diplom.diplom.service.HabitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HabitServiceImpl implements HabitService {

    private final HabitRepository habitRepository;
    private final HabitCompletionRepository habitCompletionRepository;
    private final GamificationService gamificationService;

    @Override
    @Transactional(readOnly = true)
    public List<HabitResponse> getUserHabits(User user) {
        LocalDate today = LocalDate.now();

        return habitRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(habit -> mapToResponse(habit, today))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<HabitResponse> getActiveHabits(User user) {
        LocalDate today = LocalDate.now();
        
        return habitRepository.findByUserAndIsActiveTrueOrderByCategory(user)
                .stream()
                .map(habit -> mapToResponse(habit, today))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<HabitResponse> getCompletedTodayHabits(User user) {
        LocalDate today = LocalDate.now();
        
        return habitRepository.findByUser(user)
                .stream()
                .filter(habit -> habitCompletionRepository
                        .findByHabitAndUserAndCompletedDate(habit, user, today)
                        .isPresent())
                .map(habit -> mapToResponse(habit, today))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<HabitResponse> getHabitsByCategory(User user, String category) {
        try {
            Habit.Category cat = Habit.Category.valueOf(category.toUpperCase());
            LocalDate today = LocalDate.now();
            
            return habitRepository.findByUserAndCategory(user, cat)
                    .stream()
                    .map(habit -> mapToResponse(habit, today))
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid category: " + category);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getHabitStatistics(User user) {
        List<Habit> allHabits = habitRepository.findByUser(user);
        LocalDate today = LocalDate.now();
        
        Map<String, Object> stats = new HashMap<>();
        
        // Общая статистика
        stats.put("total", allHabits.size());
        stats.put("active", (int) allHabits.stream().filter(Habit::getIsActive).count());
        stats.put("completedToday", (int) allHabits.stream()
                .filter(h -> habitCompletionRepository
                        .findByHabitAndUserAndCompletedDate(h, user, today)
                        .isPresent())
                .count());
        
        // По категориям
        Map<String, Long> byCategory = allHabits.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getCategory() != null ? h.getCategory().name() : "OTHER",
                        Collectors.counting()));
        stats.put("byCategory", byCategory);
        
        // Стрики
        int totalStreak = allHabits.stream().mapToInt(Habit::getCurrentStreak).sum();
        int bestStreak = allHabits.stream().mapToInt(Habit::getBestStreak).max().orElse(0);
        stats.put("totalStreak", totalStreak);
        stats.put("bestStreak", bestStreak);
        
        // Прогресс выполнения за неделю
        LocalDate weekStart = today.minusWeeks(1);
        long completionsThisWeek = habitCompletionRepository
                .findByUserAndCompletedDateAfter(user, weekStart)
                .size();
        stats.put("completionsThisWeek", completionsThisWeek);
        
        // Процент успешных привычек
        double successRate = allHabits.isEmpty() ? 0 : 
                (double) allHabits.stream().filter(h -> h.getCurrentStreak() > 0).count() / allHabits.size() * 100;
        stats.put("successRate", Math.round(successRate * 100.0) / 100.0);
        
        return stats;
    }

    @Override
    @Transactional
    public HabitResponse createHabit(User user, CreateHabitRequest request) {
        log.info("Creating habit with request: {}", request);
        
        Habit habit = new Habit();
        habit.setTitle(request.getTitle());
        habit.setDescription(request.getDescription());
        habit.setUser(user);
        
        // Частота
        if (request.getFrequency() != null && !request.getFrequency().isEmpty()) {
            try {
                habit.setFrequency(Habit.Frequency.valueOf(request.getFrequency().toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid frequency '{}', using default DAILY", request.getFrequency());
                habit.setFrequency(Habit.Frequency.DAILY);
            }
        }
        
        // Категория
        if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            try {
                habit.setCategory(Habit.Category.valueOf(request.getCategory().toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid category '{}', using default HEALTH", request.getCategory());
                habit.setCategory(Habit.Category.HEALTH);
            }
        }
        
        // Сложность
        if (request.getDifficulty() != null && !request.getDifficulty().isEmpty()) {
            try {
                habit.setDifficulty(Habit.Difficulty.valueOf(request.getDifficulty().toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid difficulty '{}', using default MEDIUM", request.getDifficulty());
                habit.setDifficulty(Habit.Difficulty.MEDIUM);
            }
        }
        
        habit.setTargetCount(request.getTargetCount() != null ? request.getTargetCount() : 1);
        habit.setRewardXp(request.getRewardXp() != null ? request.getRewardXp() : 
                (habit.getDifficulty() != null ? habit.getDifficulty().getBaseXp() : 10));
        habit.setRewardCoins(request.getRewardCoins() != null ? request.getRewardCoins() : 5);
        habit.setCurrentStreak(0);
        habit.setBestStreak(0);
        habit.setIsActive(true);
        
        // Даты
        habit.setStartDate(request.getStartDate() != null ? request.getStartDate() : LocalDate.now());
        habit.setEndDate(request.getEndDate());
        
        // Напоминание
        habit.setReminderTime(request.getReminderTime());
        
        // Кастомные дни для CUSTOM частоты
        if (habit.getFrequency() == Habit.Frequency.CUSTOM && request.getCustomDays() != null) {
            habit.setCustomDays(request.getCustomDays());
        }
        
        // Теги
        if (request.getTags() != null) {
            habit.setTags(request.getTags());
        }

        Habit saved = habitRepository.save(habit);
        log.info("User {} created habit: {} [Category: {}, Difficulty: {}]", 
                user.getUsername(), habit.getTitle(), habit.getCategory(), habit.getDifficulty());

        return mapToResponse(saved, LocalDate.now());
    }
    
    @Override
    @Transactional
    public HabitResponse updateHabit(User user, Long habitId, CreateHabitRequest request) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found with id: " + habitId));

        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Habit does not belong to user");
        }

        // Обновляем поля
        if (request.getTitle() != null) habit.setTitle(request.getTitle());
        if (request.getDescription() != null) habit.setDescription(request.getDescription());
        if (request.getCategory() != null) habit.setCategory(Habit.Category.valueOf(request.getCategory().toUpperCase()));
        if (request.getFrequency() != null) habit.setFrequency(Habit.Frequency.valueOf(request.getFrequency().toUpperCase()));
        if (request.getDifficulty() != null) habit.setDifficulty(Habit.Difficulty.valueOf(request.getDifficulty().toUpperCase()));
        if (request.getTargetCount() != null) habit.setTargetCount(request.getTargetCount());
        if (request.getRewardXp() != null) habit.setRewardXp(request.getRewardXp());
        if (request.getRewardCoins() != null) habit.setRewardCoins(request.getRewardCoins());
        if (request.getEndDate() != null) habit.setEndDate(request.getEndDate());
        if (request.getReminderTime() != null) habit.setReminderTime(request.getReminderTime());
        if (request.getCustomDays() != null) habit.setCustomDays(request.getCustomDays());
        if (request.getTags() != null) habit.setTags(request.getTags());

        Habit updated = habitRepository.save(habit);
        log.info("User {} updated habit: {}", user.getUsername(), habitId);

        return mapToResponse(updated, LocalDate.now());
    }

    @Override
    @Transactional
    public HabitResponse completeHabit(User user, Long habitId, int count) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found with id: " + habitId));

        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Habit does not belong to user");
        }
        
        if (!habit.getIsActive()) {
            throw new RuntimeException("Habit is not active");
        }

        LocalDate today = LocalDate.now();

        // Проверяем выполнение за сегодня
        Optional<HabitCompletion> existingCompletion = habitCompletionRepository
                .findByHabitAndUserAndCompletedDate(habit, user, today);
        
        int currentCount = existingCompletion.map(HabitCompletion::getCount).orElse(0);
        
        if (currentCount >= habit.getTargetCount()) {
            throw new RuntimeException("Habit already completed for today (target: " + habit.getTargetCount() + ")");
        }

        // Создаем или обновляем запись о выполнении
        HabitCompletion completion = existingCompletion.orElse(new HabitCompletion());
        completion.setHabit(habit);
        completion.setUser(user);
        completion.setCompletedDate(today);
        completion.setCount(currentCount + count);
        habitCompletionRepository.save(completion);

        // Обновляем статистику привычки
        habit.setLastCompletedAt(LocalDateTime.now());
        habit.setTotalCompletions(habit.getTotalCompletions() + count);
        
        // Проверяем, достигли ли цели на сегодня
        if (completion.getCount() >= habit.getTargetCount()) {
            updateHabitStreak(habit);
            
            // Бонус за полное выполнение
            int bonusXp = habit.getRewardXp();
            int bonusCoins = habit.getRewardCoins();
            
            gamificationService.addXp(user, bonusXp, "HABIT_COMPLETION");
            gamificationService.addCoins(user, bonusCoins, "HABIT_COMPLETION");
            
            log.info("User {} fully completed habit: {} (+{} XP, +{} coins)", 
                    user.getUsername(), habit.getTitle(), bonusXp, bonusCoins);
        } else {
            // Частичное выполнение - пропорциональная награда
            int partialXp = (int)(habit.getRewardXp() * ((double)completion.getCount() / habit.getTargetCount()));
            gamificationService.addXp(user, partialXp, "HABIT_PARTIAL");
            log.info("User {} partially completed habit: {} (+{} XP)", user.getUsername(), habit.getTitle(), partialXp);
        }

        habitRepository.save(habit);
        
        return mapToResponse(habit, today);
    }
    
    @Override
    @Transactional
    public HabitResponse uncompleteHabit(User user, Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Habit does not belong to user");
        }

        LocalDate today = LocalDate.now();
        
        // Удаляем запись о выполнении за сегодня
        habitCompletionRepository.findByHabitAndUserAndCompletedDate(habit, user, today)
                .ifPresent(habitCompletionRepository::delete);
        
        // Сбрасываем серию
        habit.setCurrentStreak(Math.max(0, habit.getCurrentStreak() - 1));
        habit.setLastCompletedAt(null);
        
        habitRepository.save(habit);
        log.info("User {} undone habit completion: {}", user.getUsername(), habit.getTitle());
        
        return mapToResponse(habit, today);
    }

    @Override
    @Transactional
    public void deleteHabit(User user, Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found with id: " + habitId));

        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Habit does not belong to user");
        }

        habitRepository.delete(habit);
        log.info("User {} deleted habit: {}", user.getUsername(), habit.getTitle());
    }

    @Override
    @Transactional
    public void updateHabitStreaks(User user) {
        List<Habit> habits = habitRepository.findByUser(user);
        habits.forEach(this::updateHabitStreak);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<HabitResponse> getOverdueHabits(User user) {
        LocalDate today = LocalDate.now();
        
        return habitRepository.findByUserAndIsActiveTrueOrderByCategory(user)
                .stream()
                .filter(habit -> {
                    boolean completedToday = habitCompletionRepository
                            .findByHabitAndUserAndCompletedDate(habit, user, today)
                            .isPresent();
                    
                    // Просрочено если не выполнено и дедлайн прошел
                    return !completedToday && habit.getEndDate() != null && 
                           habit.getEndDate().isBefore(today);
                })
                .map(habit -> mapToResponse(habit, today))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void checkAndRemindHabits(User user) {
        LocalTime now = LocalTime.now();
        LocalDate today = LocalDate.now();
        
        List<Habit> habitsWithReminders = habitRepository.findByUserAndIsActiveTrueOrderByCategory(user)
                .stream()
                .filter(habit -> habit.getReminderTime() != null)
                .filter(habit -> {
                    // Проверяем, выполнено ли сегодня
                    boolean completedToday = habitCompletionRepository
                            .findByHabitAndUserAndCompletedDate(habit, user, today)
                            .isPresent();
                    
                    // Напоминаем если не выполнено и время пришло
                    return !completedToday && 
                           habit.getReminderTime().isBefore(now.plusMinutes(5)) &&
                           habit.getReminderTime().isAfter(now.minusMinutes(5));
                })
                .collect(Collectors.toList());
        
        for (Habit habit : habitsWithReminders) {
            log.info("REMINDER: User {} - habit '{}' needs attention!", 
                    user.getUsername(), habit.getTitle());
            // Здесь можно добавить отправку push/email/SMS уведомлений
        }
    }

    /**
     * Обновление серии привычки
     */
    private void updateHabitStreak(Habit habit) {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        boolean completedToday = habitCompletionRepository
                .findByHabitAndUserAndCompletedDate(habit, habit.getUser(), today)
                .isPresent();

        boolean completedYesterday = habitCompletionRepository
                .findByHabitAndUserAndCompletedDate(habit, habit.getUser(), yesterday)
                .isPresent();

        if (completedToday) {
            // Проверяем, достигли ли targetCount
            Optional<HabitCompletion> completion = habitCompletionRepository
                    .findByHabitAndUserAndCompletedDate(habit, habit.getUser(), today);
            
            if (completion.isPresent() && completion.get().getCount() >= habit.getTargetCount()) {
                if (completedYesterday) {
                    habit.setCurrentStreak(habit.getCurrentStreak() + 1);
                } else {
                    habit.setCurrentStreak(1);
                }

                if (habit.getCurrentStreak() > habit.getBestStreak()) {
                    habit.setBestStreak(habit.getCurrentStreak());
                }
            }
        } else if (!completedToday && !completedYesterday && habit.getCurrentStreak() > 0) {
            // Серия прервана - увеличиваем счетчик неудач
            habit.setFailedCount(habit.getFailedCount() + 1);
            habit.setCurrentStreak(0);
            log.warn("Habit streak broken for user {}: {}", habit.getUser().getUsername(), habit.getTitle());
        }

        habitRepository.save(habit);
    }
    
    /**
     * Маппинг entity -> response с дополнительной логикой
     */
    private HabitResponse mapToResponse(Habit habit, LocalDate today) {
        // Получаем выполнение за сегодня
        Optional<HabitCompletion> todayCompletion = habitCompletionRepository
                .findByHabitAndUserAndCompletedDate(habit, habit.getUser(), today);
        
        int todayCount = todayCompletion.map(HabitCompletion::getCount).orElse(0);
        boolean isCompletedToday = todayCount >= habit.getTargetCount();
        
        // Расчет процента выполнения
        double completionRate = habit.getTargetCount() > 0 ? 
                (double) todayCount / habit.getTargetCount() * 100 : 0;
        
        // Дней до конца челленджа
        Integer daysUntilDue = null;
        if (habit.getEndDate() != null) {
            daysUntilDue = (int) ChronoUnit.DAYS.between(today, habit.getEndDate());
        }
        
        return HabitResponse.builder()
                .id(habit.getId())
                .title(habit.getTitle())
                .description(habit.getDescription())
                .category(habit.getCategory() != null ? habit.getCategory().name() : "OTHER")
                .categoryIcon(habit.getCategory() != null ? habit.getCategory().getIcon() : "fas fa-folder")
                .frequency(habit.getFrequency().name())
                .targetCount(habit.getTargetCount())
                .currentStreak(habit.getCurrentStreak())
                .bestStreak(habit.getBestStreak())
                .difficulty(habit.getDifficulty() != null ? habit.getDifficulty().name() : "MEDIUM")
                .difficultyColor(habit.getDifficulty() != null ? habit.getDifficulty().getColorCode() : "#3b82f6")
                .rewardXp(habit.getRewardXp())
                .rewardCoins(habit.getRewardCoins())
                .isActive(habit.getIsActive())
                .startDate(habit.getStartDate())
                .endDate(habit.getEndDate())
                .reminderTime(habit.getReminderTime())
                .customDays(habit.getCustomDays())
                .tags(habit.getTags())
                .lastCompletedAt(habit.getLastCompletedAt())
                .totalCompletions(habit.getTotalCompletions())
                .failedCount(habit.getFailedCount())
                .createdAt(habit.getCreatedAt())
                .todayCount(todayCount)
                .isCompletedToday(isCompletedToday)
                .completionRate(Math.round(completionRate * 100.0) / 100.0)
                .daysUntilDue(daysUntilDue)
                .build();
    }
}