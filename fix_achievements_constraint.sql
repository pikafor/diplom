-- ============================================
-- Исправление ограничения condition_type
-- Дата: 2026-04-01
-- Описание: Обновление CHECK ограничения для achievements
-- ============================================

-- Шаг 1: Удаляем старое ограничение
ALTER TABLE achievements 
DROP CONSTRAINT IF EXISTS achievements_condition_type_check;

-- Шаг 2: Создаем новое ограничение со всеми типами
ALTER TABLE achievements 
ADD CONSTRAINT achievements_condition_type_check 
CHECK (
    condition_type IN (
        'COMPLETED_TASKS',
        'TOTAL_XP',
        'LEVEL',
        'STREAK',
        'PET_LEVEL',
        'POMODORO_COUNT',
        'TOTAL_COINS',
        'HABIT_STREAK',
        'EARLY_TASK',
        'NIGHT_TASK',
        'WEEKEND_TASKS',
        'PERFECT_DAY',
        'COMEBACK',
        'ITEMS_OWNED',
        'PET_HAPPINESS'
    )
);

-- Проверка успешности
SELECT conname as constraint_name, pg_get_constraintdef(oid) as constraint_definition
FROM pg_constraint
WHERE conrelid = 'achievements'::regclass 
AND contype = 'c';

-- Теперь можно вставлять данные с COINS (используем TOTAL_COINS)
