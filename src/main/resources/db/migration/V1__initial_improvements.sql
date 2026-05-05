-- ============================================
-- ПОЛНАЯ МИГРАЦИЯ БАЗЫ ДАННЫХ
-- Дата: 2026-04-01
-- Описание: Все улучшения для Task, Habit, Shop систем
-- ============================================

-- ============================================
-- ЧАСТЬ 1: Улучшение системы задач (Tasks)
-- ============================================

-- 1.1 Добавление колонок в таблицу tasks
ALTER TABLE tasks 
ADD COLUMN IF NOT EXISTS category VARCHAR(50) DEFAULT 'OTHER',
ADD COLUMN IF NOT EXISTS due_date DATE,
ADD COLUMN IF NOT EXISTS coin_reward INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS estimated_minutes INTEGER,
ADD COLUMN IF NOT EXISTS actual_minutes INTEGER,
ADD COLUMN IF NOT EXISTS recurrence_type VARCHAR(50),
ADD COLUMN IF NOT EXISTS recurrence_value INTEGER,
ADD COLUMN IF NOT EXISTS parent_task_id BIGINT,
ADD COLUMN IF NOT EXISTS is_recurring BOOLEAN DEFAULT FALSE;

-- 1.2 Создание таблицы для тегов задач
CREATE TABLE IF NOT EXISTS task_tags (
    task_id BIGINT REFERENCES tasks(id) ON DELETE CASCADE,
    tag VARCHAR(50),
    PRIMARY KEY (task_id, tag)
);

-- ============================================
-- ЧАСТЬ 2: Улучшение системы предметов (Shop)
-- ============================================

-- 2.1 Добавление характеристик предметов
ALTER TABLE shop_items 
ADD COLUMN IF NOT EXISTS rarity VARCHAR(50) DEFAULT 'COMMON',
ADD COLUMN IF NOT EXISTS level_requirement INTEGER DEFAULT 1,
ADD COLUMN IF NOT EXISTS bonus_xp INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS bonus_coins INTEGER DEFAULT 0;

-- ============================================
-- ЧАСТЬ 3: Улучшение системы привычек (Habits)
-- ============================================

-- 3.1 Добавление расширенных полей в habits
ALTER TABLE habits 
ADD COLUMN IF NOT EXISTS category VARCHAR(50) DEFAULT 'HEALTH',
ADD COLUMN IF NOT EXISTS difficulty VARCHAR(50) DEFAULT 'MEDIUM',
ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS start_date DATE,
ADD COLUMN IF NOT EXISTS end_date DATE,
ADD COLUMN IF NOT EXISTS reminder_time TIME,
ADD COLUMN IF NOT EXISTS custom_days INTEGER[],
ADD COLUMN IF NOT EXISTS last_completed_at TIMESTAMP,
ADD COLUMN IF NOT EXISTS total_completions INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS failed_count INTEGER DEFAULT 0;

-- 3.2 Обновление таблицы habit_completions
ALTER TABLE habit_completions
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 3.3 Создание таблицы для тегов привычек
CREATE TABLE IF NOT EXISTS habit_tags (
    habit_id BIGINT REFERENCES habits(id) ON DELETE CASCADE,
    tag VARCHAR(50),
    PRIMARY KEY (habit_id, tag)
);

-- ============================================
-- ЧАСТЬ 4: Система пресетов экипировки
-- ============================================

-- 4.1 Создание таблицы equipment_presets
CREATE TABLE IF NOT EXISTS equipment_presets (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE NOT NULL,
    name VARCHAR(100) NOT NULL,
    weapon_code VARCHAR(50),
    armor_code VARCHAR(50),
    helmet_code VARCHAR(50),
    accessory_code VARCHAR(50),
    is_active BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- ЧАСТЬ 5: Индексы для производительности
-- ============================================

-- Задачи
CREATE INDEX IF NOT EXISTS idx_tasks_category ON tasks(category);
CREATE INDEX IF NOT EXISTS idx_tasks_due_date ON tasks(due_date);
CREATE INDEX IF NOT EXISTS idx_tasks_priority ON tasks(priority);
CREATE INDEX IF NOT EXISTS idx_tasks_user_active ON tasks(user_id);

-- Привычки
CREATE INDEX IF NOT EXISTS idx_habits_category ON habits(category);
CREATE INDEX IF NOT EXISTS idx_habits_user_active ON habits(user_id, is_active);
CREATE INDEX IF NOT EXISTS idx_habits_difficulty ON habits(difficulty);

-- Предметы
CREATE INDEX IF NOT EXISTS idx_shop_items_rarity ON shop_items(rarity);
CREATE INDEX IF NOT EXISTS idx_shop_items_type ON shop_items(item_type);

-- Пресеты
CREATE INDEX IF NOT EXISTS idx_equipment_presets_user ON equipment_presets(user_id);
CREATE INDEX IF NOT EXISTS idx_equipment_presets_active ON equipment_presets(is_active);

-- Выполнения привычек
CREATE INDEX IF NOT EXISTS idx_habit_completions_date ON habit_completions(completed_date);
CREATE INDEX IF NOT EXISTS idx_habit_completions_user_date ON habit_completions(user_id, completed_date);

-- ============================================
-- ЧАСТЬ 6: Обновление тестовых данных
-- ============================================

-- 6.1 Обновление редкости предметов
UPDATE shop_items SET rarity = 'COMMON' WHERE price_coins < 500 OR price_coins IS NULL;
UPDATE shop_items SET rarity = 'UNCOMMON' WHERE price_coins >= 500 AND price_coins < 1000;
UPDATE shop_items SET rarity = 'RARE' WHERE price_coins >= 1000 AND price_coins < 2500;
UPDATE shop_items SET rarity = 'EPIC' WHERE price_coins >= 2500 AND price_coins < 5000;
UPDATE shop_items SET rarity = 'LEGENDARY' WHERE price_coins >= 5000 AND price_coins < 10000;
UPDATE shop_items SET rarity = 'MYTHIC' WHERE price_coins >= 10000;

-- 6.2 Обновление категорий для существующих привычек (если есть)
UPDATE habits SET category = 'HEALTH' WHERE category IS NULL OR category = '';
UPDATE habits SET difficulty = 'MEDIUM' WHERE difficulty IS NULL OR difficulty = '';
UPDATE habits SET is_active = TRUE WHERE is_active IS NULL;

-- 6.3 Обновление категорий для существующих задач (если есть)
UPDATE tasks SET category = 'OTHER' WHERE category IS NULL OR category = '';

-- ============================================
-- ЧАСТЬ 7: Комментарии к колонкам
-- ============================================

COMMENT ON COLUMN tasks.category IS 'Категория задачи: WORK, STUDY, HEALTH, etc.';
COMMENT ON COLUMN tasks.due_date IS 'Дедлайн выполнения задачи';
COMMENT ON COLUMN tasks.coin_reward IS 'Награда монетами за выполнение';
COMMENT ON COLUMN tasks.recurrence_type IS 'Тип повторения: DAILY, WEEKLY, MONTHLY, CUSTOM';
COMMENT ON COLUMN tasks.is_recurring IS 'Является ли повторяющейся задачей';

COMMENT ON COLUMN shop_items.rarity IS 'Редкость предмета: COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC';
COMMENT ON COLUMN shop_items.level_requirement IS 'Минимальный уровень игрока для использования';
COMMENT ON COLUMN shop_items.bonus_xp IS 'Бонус к опыту (%) при использовании';
COMMENT ON COLUMN shop_items.bonus_coins IS 'Бонус к монетам (%) при использовании';

COMMENT ON COLUMN habits.category IS 'Категория привычки: HEALTH, FITNESS, STUDY, etc.';
COMMENT ON COLUMN habits.difficulty IS 'Сложность: EASY, MEDIUM, HARD, EXTREME';
COMMENT ON COLUMN habits.is_active IS 'Активна ли привычка';
COMMENT ON COLUMN habits.start_date IS 'Дата начала привычки/челленджа';
COMMENT ON COLUMN habits.end_date IS 'Дата окончания челленджа';
COMMENT ON COLUMN habits.reminder_time IS 'Время напоминания о привычке';
COMMENT ON COLUMN habits.custom_days IS 'Дни недели для CUSTOM частоты [1,3,5]';
COMMENT ON COLUMN habits.total_completions IS 'Общее количество выполнений';
COMMENT ON COLUMN habits.failed_count IS 'Количество неудач (прерванных серий)';

COMMENT ON COLUMN equipment_presets.name IS 'Название пресета экипировки';
COMMENT ON COLUMN equipment_presets.weapon_code IS 'Код экипированного оружия';
COMMENT ON COLUMN equipment_presets.armor_code IS 'Код экипированной брони';
COMMENT ON COLUMN equipment_presets.helmet_code IS 'Код экипированного шлема';
COMMENT ON COLUMN equipment_presets.accessory_code IS 'Код экипированного аксессуара';
COMMENT ON COLUMN equipment_presets.is_active IS 'Является ли активным пресетом';

-- ============================================
-- ПРОВЕРКА УСПЕШНОСТИ
-- ============================================

-- Показать все созданные таблицы
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
ORDER BY table_name;

-- Показать колонки основных таблиц
SELECT 
    table_name,
    column_name,
    data_type,
    column_default,
    is_nullable
FROM information_schema.columns
WHERE table_name IN ('tasks', 'habits', 'shop_items', 'equipment_presets')
ORDER BY table_name, ordinal_position;

-- Показать количество индексов
SELECT COUNT(*) as total_indexes
FROM pg_indexes 
WHERE schemaname = 'public';
