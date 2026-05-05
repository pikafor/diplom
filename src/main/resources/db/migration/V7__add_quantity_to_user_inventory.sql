-- Добавляем колонку quantity в таблицу user_inventory с значением по умолчанию 1
ALTER TABLE user_inventory ADD COLUMN IF NOT EXISTS quantity INTEGER DEFAULT 1;

-- Обновляем существующие записи
UPDATE user_inventory SET quantity = 1 WHERE quantity IS NULL;

-- Делаем колонку NOT NULL
ALTER TABLE user_inventory ALTER COLUMN quantity SET NOT NULL;

-- Комментарий к колонке
COMMENT ON COLUMN user_inventory.quantity IS 'Количество предмета в инвентаре';