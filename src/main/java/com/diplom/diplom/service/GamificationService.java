package com.diplom.diplom.service;

import com.diplom.diplom.entity.User;

public interface GamificationService {

    /**
     * Добавляет XP пользователю
     * @param user пользователь
     * @param xpAmount количество XP
     * @param source источник (например, "TASK", "HABIT", "POMODORO")
     */
    void addXp(User user, int xpAmount, String source);

    /**
     * Добавляет монеты пользователю
     */
    void addCoins(User user, int coinsAmount, String source);

    /**
     * Добавляет гемы пользователю
     */
    void addGems(User user, int gemsAmount, String source);

    /**
     * Получает количество XP для следующего уровня
     */
    int getXpForNextLevel(User user);

    /**
     * Получает прогресс в процентах до следующего уровня
     */
    int getProgressPercent(User user);

    /**
     * Проверяет и обновляет серию выполнения задач
     */
    void updateStreak(User user);

    /**
     * Проверяет, выполнена ли задача сегодня
     */
    boolean hasCompletedTaskToday(User user);
}