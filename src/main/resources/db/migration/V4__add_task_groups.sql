-- Миграция для добавления групп задач
-- V4__add_task_groups.sql

-- Создаем таблицу групп задач
CREATE TABLE IF NOT EXISTS task_groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    color_code VARCHAR(20) DEFAULT '#6b7280',
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Добавляем поле group_id в таблицу задач
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS group_id BIGINT REFERENCES task_groups(id) ON DELETE SET NULL;

-- Индексы для улучшения производительности
CREATE INDEX IF NOT EXISTS idx_task_groups_user_id ON task_groups(user_id);
CREATE INDEX IF NOT EXISTS idx_tasks_group_id ON tasks(group_id);

-- Комментарии
COMMENT ON TABLE task_groups IS 'Группы задач для организации и фильтрации';
COMMENT ON COLUMN task_groups.color_code IS 'Цвет группы для визуального отображения';
COMMENT ON COLUMN tasks.group_id IS 'Ссылка на группу задачи (может быть NULL)';
