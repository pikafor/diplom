-- ============================================
-- Миграция: Обновление таблицы achievements
-- Дата: 2026-04-01
-- Описание: Добавление reward_xp, reward_coins, category
-- ============================================

-- Добавить новые колонки в achievements
ALTER TABLE achievements 
ADD COLUMN IF NOT EXISTS reward_xp INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS reward_coins INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS category VARCHAR(50) DEFAULT 'OTHER';

-- Комментарии к колонкам
COMMENT ON COLUMN achievements.reward_xp IS 'Награда опытом за достижение';
COMMENT ON COLUMN achievements.reward_coins IS 'Награда монетами за достижение';
COMMENT ON COLUMN achievements.category IS 'Категория достижения: TASKS, PROGRESSION, CONSISTENCY, PET, FOCUS, HABITS, WEALTH, SPECIAL';

-- Индексы для производительности
CREATE INDEX IF NOT EXISTS idx_achievements_category ON achievements(category);
CREATE INDEX IF NOT EXISTS idx_achievements_condition_type ON achievements(condition_type);

-- Проверка структуры
SELECT 
    column_name, 
    data_type, 
    column_default,
    is_nullable
FROM information_schema.columns
WHERE table_name = 'achievements'
ORDER BY ordinal_position;
