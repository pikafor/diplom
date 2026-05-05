-- ============================================
-- Миграция базы данных: Улучшение системы предметов
-- Дата: 2026-04-01
-- Описание: Добавление новых характеристик предметов
-- ============================================

-- 1. Добавление новых колонок в таблицу shop_items
ALTER TABLE shop_items 
ADD COLUMN IF NOT EXISTS rarity VARCHAR(50) DEFAULT 'COMMON',
ADD COLUMN IF NOT EXISTS level_requirement INTEGER DEFAULT 1,
ADD COLUMN IF NOT EXISTS bonus_xp INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS bonus_coins INTEGER DEFAULT 0;

-- 2. Создание таблицы для тегов задач
CREATE TABLE IF NOT EXISTS task_tags (
    task_id BIGINT REFERENCES tasks(id) ON DELETE CASCADE,
    tag VARCHAR(50),
    PRIMARY KEY (task_id, tag)
);

-- 3. Создание таблицы для пресетов экипировки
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

-- 4. Индексы для улучшения производительности
CREATE INDEX IF NOT EXISTS idx_tasks_category ON tasks(category);
CREATE INDEX IF NOT EXISTS idx_tasks_due_date ON tasks(due_date);
CREATE INDEX IF NOT EXISTS idx_tasks_priority ON tasks(priority);
CREATE INDEX IF NOT EXISTS idx_shop_items_rarity ON shop_items(rarity);
CREATE INDEX IF NOT EXISTS idx_equipment_presets_user ON equipment_presets(user_id);

-- 5. Обновление существующих предметов (примеры)
-- Для тестовых данных можно установить редкость
UPDATE shop_items SET rarity = 'COMMON' WHERE code IN ('iron_sword', 'leather_armor');
UPDATE shop_items SET rarity = 'UNCOMMON' WHERE code IN ('steel_sword', 'chainmail');
UPDATE shop_items SET rarity = 'RARE' WHERE code IN ('magic_sword', 'plate_armor');
UPDATE shop_items SET rarity = 'EPIC' WHERE code IN ('dragon_blade', 'dragon_armor');
UPDATE shop_items SET rarity = 'LEGENDARY' WHERE code IN ('legendary_sword', 'legendary_armor');
UPDATE shop_items SET rarity = 'MYTHIC' WHERE code IN ('mythic_staff', 'mythic_robe');

COMMENT ON COLUMN shop_items.rarity IS 'Редкость предмета: COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC';
COMMENT ON COLUMN shop_items.level_requirement IS 'Минимальный уровень игрока для использования предмета';
COMMENT ON COLUMN shop_items.bonus_xp IS 'Бонус к получаемому опыту при использовании предмета (в процентах)';
COMMENT ON COLUMN shop_items.bonus_coins IS 'Бонус к получаемым монетам при использовании предмета (в процентах)';
