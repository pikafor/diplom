# 🐛 Исправление ошибки: column "reward_xp" does not exist

## ❌ Проблема

```
ERROR: столбец "reward_xp" в таблице "achievements" не существует
LINE 1: ...scription, icon, condition_type, condition_value, reward_xp,...
SQL state: 42703
```

**Причина:** В таблице `achievements` отсутствуют новые колонки:
- `reward_xp` - награда опытом
- `reward_coins` - награда монетами  
- `category` - категория достижения

---

## ✅ Решение

### Вариант 1: Автоматическое применение (рекомендуется)

Просто запустите приложение - миграция применится автоматически:

```bash
./gradlew bootRun
```

Миграция `V3__add_achievement_rewards.sql` находится в `src/main/resources/db/migration/` и применится автоматически через Flyway.

---

### Вариант 2: Ручное применение миграции

```bash
# Подключитесь к БД
psql -U postgres -d diplom

# Примените миграцию
\i src/main/resources/db/migration/V3__add_achievement_rewards.sql

# Выйдите
\q
```

---

### Вариант 3: Через pgAdmin

1. Откройте **pgAdmin**
2. Подключитесь к базе данных `diplom`
3. Откройте **Query Tool**
4. Выполните SQL:

```sql
ALTER TABLE achievements 
ADD COLUMN IF NOT EXISTS reward_xp INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS reward_coins INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS category VARCHAR(50) DEFAULT 'OTHER';

COMMENT ON COLUMN achievements.reward_xp IS 'Награда опытом за достижение';
COMMENT ON COLUMN achievements.reward_coins IS 'Награда монетами за достижение';
COMMENT ON COLUMN achievements.category IS 'Категория достижения';

CREATE INDEX IF NOT EXISTS idx_achievements_category ON achievements(category);
CREATE INDEX IF NOT EXISTS idx_achievements_condition_type ON achievements(condition_type);
```

---

## ✔️ Проверка успешности

### SQL запрос для проверки:

```sql
SELECT 
    column_name, 
    data_type, 
    column_default,
    is_nullable
FROM information_schema.columns
WHERE table_name = 'achievements'
ORDER BY ordinal_position;
```

**Ожидаемый результат:**
```
column_name     | data_type        | column_default | is_nullable
----------------+------------------+----------------+-------------
id              | bigint           |                | NO
code            | character varying|                | NO
title           | character varying|                | NO
description     | character varying|                | YES
icon            | character varying|                | YES
condition_type  | character varying|                | NO
condition_value | integer          |                | NO
reward_xp       | integer          |                | YES      <-- Должна быть!
reward_coins    | integer          |                | YES      <-- Должна быть!
category        | character varying|                | YES      <-- Должна быть!
```

---

## 🚀 Применение тестовых данных

После добавления колонок можно заполнить таблицу данными:

### Вариант A: Через новый файл

```bash
psql -U postgres -d diplom
\i C:\Users\beluga\Desktop\diplom\populate_achievements_and_items.sql
```

Этот файл автоматически добавит недостающие колонки перед заполнением данными.

### Вариант B: Через data.sql

При старте приложения с чистой базой:

```bash
./gradlew bootRun
```

Файл `data.sql` автоматически применится.

---

## 🎯 Итог

После применения миграции таблица `achievements` будет иметь структуру:

```sql
CREATE TABLE achievements (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    icon VARCHAR(50),
    condition_type VARCHAR(50) NOT NULL,
    condition_value INTEGER NOT NULL,
    reward_xp INTEGER DEFAULT 0,        -- НОВОЕ!
    reward_coins INTEGER DEFAULT 0,     -- НОВОЕ!
    category VARCHAR(50) DEFAULT 'OTHER' -- НОВОЕ!
);
```

---

## 📚 Дополнительные файлы

- [`V3__add_achievement_rewards.sql`](src/main/resources/db/migration/V3__add_achievement_rewards.sql) - Миграция
- [`populate_achievements_and_items.sql`](populate_achievements_and_items.sql) - Тестовые данные
- [`POPULATE_DATA_GUIDE.md`](POPULATE_DATA_GUIDE.md) - Полная инструкция

---

**Успехов!** 🎉

После применения миграции ошибка исчезнет, и вы сможете заполнить таблицу достижениями с наградами.
