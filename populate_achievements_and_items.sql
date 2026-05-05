-- ============================================
-- ТЕСТОВЫЕ ДАННЫЕ: Достижения и Предметы
-- Дата: 2026-04-01
-- Описание: Заполнение таблиц achievements и shop_items
-- ============================================

-- Сначала применяем миграцию для добавления новых колонок
-- Если колонки уже существуют, будет предупреждение - это нормально

ALTER TABLE achievements 
ADD COLUMN IF NOT EXISTS reward_xp INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS reward_coins INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS category VARCHAR(50) DEFAULT 'OTHER';

-- ============================================
-- ЧАСТЬ 1: Достижения (Achievements)
-- ============================================

INSERT INTO achievements (code, title, description, icon, condition_type, condition_value, reward_xp, reward_coins, category) VALUES
    -- Достижения за задачи
    ('first_task', 'Первый шаг', 'Выполнить первую задачу', 'fas fa-feather-alt', 'COMPLETED_TASKS', 1, 50, 10, 'TASKS'),
    ('task_master_5', 'Мастер задач', 'Выполнить 5 задач', 'fas fa-check-double', 'COMPLETED_TASKS', 5, 100, 25, 'TASKS'),
    ('task_master_10', 'Организатор', 'Выполнить 10 задач', 'fas fa-tasks', 'COMPLETED_TASKS', 10, 200, 50, 'TASKS'),
    ('task_master_25', 'Профессионал', 'Выполнить 25 задач', 'fas fa-medal', 'COMPLETED_TASKS', 25, 500, 100, 'TASKS'),
    ('task_master_50', 'Эксперт', 'Выполнить 50 задач', 'fas fa-award', 'COMPLETED_TASKS', 50, 1000, 200, 'TASKS'),
    ('task_master_100', 'Легенда продуктивности', 'Выполнить 100 задач', 'fas fa-trophy', 'COMPLETED_TASKS', 100, 2500, 500, 'TASKS'),
    
    -- Достижения за XP
    ('xp_100', 'Новичок XP', 'Накопить 100 XP', 'fas fa-seedling', 'TOTAL_XP', 100, 50, 20, 'PROGRESSION'),
    ('xp_500', 'Энтузиаст', 'Накопить 500 XP', 'fas fa-fire', 'TOTAL_XP', 500, 150, 50, 'PROGRESSION'),
    ('xp_1000', 'Боец', 'Накопить 1000 XP', 'fas fa-fist-raised', 'TOTAL_XP', 1000, 300, 100, 'PROGRESSION'),
    ('xp_2500', 'Ветеран', 'Накопить 2500 XP', 'fas fa-shield-alt', 'TOTAL_XP', 2500, 750, 200, 'PROGRESSION'),
    ('xp_5000', 'Герой', 'Накопить 5000 XP', 'fas fa-dragon', 'TOTAL_XP', 5000, 1500, 400, 'PROGRESSION'),
    ('xp_10000', 'Чемпион', 'Накопить 10000 XP', 'fas fa-crown', 'TOTAL_XP', 10000, 3000, 800, 'PROGRESSION'),
    
    -- Достижения за уровни
    ('level_3', 'Стажер', 'Достичь 3 уровня', 'fas fa-user-graduate', 'LEVEL', 3, 100, 50, 'PROGRESSION'),
    ('level_5', 'Специалист', 'Достичь 5 уровня', 'fas fa-user-tie', 'LEVEL', 5, 250, 100, 'PROGRESSION'),
    ('level_10', 'Эксперт', 'Достичь 10 уровня', 'fas fa-user-ninja', 'LEVEL', 10, 500, 200, 'PROGRESSION'),
    ('level_15', 'Мастер', 'Достичь 15 уровня', 'fas fa-user-astronaut', 'LEVEL', 15, 1000, 400, 'PROGRESSION'),
    ('level_20', 'Легенда', 'Достичь 20 уровня', 'fas fa-star', 'LEVEL', 20, 2000, 800, 'PROGRESSION'),
    
    -- Достижения за серии (Streak)
    ('streak_3', 'Начинающий', '3 дня подряд', 'fas fa-calendar-day', 'STREAK', 3, 75, 30, 'CONSISTENCY'),
    ('streak_7', 'Неделя силы', '7 дней подряд', 'fas fa-calendar-week', 'STREAK', 7, 200, 75, 'CONSISTENCY'),
    ('streak_14', 'Две недели', '14 дней подряд', 'fas fa-calendar-check', 'STREAK', 14, 400, 150, 'CONSISTENCY'),
    ('streak_30', 'Месяц дисциплины', '30 дней подряд', 'fas fa-calendar-alt', 'STREAK', 30, 1000, 300, 'CONSISTENCY'),
    ('streak_60', 'Два месяца', '60 дней подряд', 'fas fa-calendar-times', 'STREAK', 60, 2000, 600, 'CONSISTENCY'),
    ('streak_90', 'Квартал упорства', '90 дней подряд', 'fas fa-calendar-star', 'STREAK', 90, 3000, 900, 'CONSISTENCY'),
    ('streak_365', 'Год победителя', '365 дней подряд', 'fas fa-trophy', 'STREAK', 365, 10000, 2000, 'CONSISTENCY'),
    
    -- Достижения за питомца
    ('pet_level_5', 'Друг питомца', 'Достичь 5 уровня питомца', 'fas fa-paw', 'PET_LEVEL', 5, 150, 50, 'PET'),
    ('pet_level_10', 'Заботливый хозяин', 'Достичь 10 уровня питомца', 'fas fa-dog', 'PET_LEVEL', 10, 400, 150, 'PET'),
    ('pet_level_15', 'Любящий родитель', 'Достичь 15 уровня питомца', 'fas fa-heart', 'PET_LEVEL', 15, 800, 300, 'PET'),
    ('pet_max_happiness', 'Счастливый питомец', 'Максимальное счастье питомца', 'fas fa-smile-beam', 'PET_HAPPINESS', 100, 200, 100, 'PET'),
    
    -- Достижения за Pomodoro
    ('pomodoro_1', 'Первый фокус', 'Завершить 1 сессию помодоро', 'fas fa-clock', 'POMODORO_COUNT', 1, 25, 10, 'FOCUS'),
    ('pomodoro_10', 'Любитель фокуса', '10 сессий помодоро', 'fas fa-hourglass-start', 'POMODORO_COUNT', 10, 200, 75, 'FOCUS'),
    ('pomodoro_25', 'Фокусник', '25 сессий помодоро', 'fas fa-hourglass-half', 'POMODORO_COUNT', 25, 500, 150, 'FOCUS'),
    ('pomodoro_50', 'Мастер концентрации', '50 сессий помодоро', 'fas fa-hourglass-end', 'POMODORO_COUNT', 50, 1000, 300, 'FOCUS'),
    ('pomodoro_100', 'Бог фокуса', '100 сессий помодоро', 'fas fa-brain', 'POMODORO_COUNT', 100, 2000, 600, 'FOCUS'),
    
    -- Достижения за привычки
    ('habit_3', 'Формирование', 'Выполнять привычку 3 дня', 'fas fa-spa', 'HABIT_STREAK', 3, 50, 25, 'HABITS'),
    ('habit_7', 'Вхождение', 'Выполнять привычку 7 дней', 'fas fa-sync', 'HABIT_STREAK', 7, 150, 50, 'HABITS'),
    ('habit_10', 'Привычка - сила', 'Выполнять привычку 10 дней', 'fas fa-check-double', 'HABIT_STREAK', 10, 250, 100, 'HABITS'),
    ('habit_21', '21 день', 'Полный цикл формирования', 'fas fa-loop', 'HABIT_STREAK', 21, 600, 200, 'HABITS'),
    ('habit_30', 'Образ жизни', '30 дней привычки', 'fas fa-infinity', 'HABIT_STREAK', 30, 1000, 400, 'HABITS'),
    
    -- Достижения за богатство
    ('rich_100', 'Копитель', '100 монет', 'fas fa-piggy-bank', 'TOTAL_COINS', 100, 0, 0, 'WEALTH'),
    ('rich_500', 'Состоятельный', '500 монет', 'fas fa-sack-dollar', 'TOTAL_COINS', 500, 100, 50, 'WEALTH'),
    ('rich_1000', 'Богач', '1000 монет', 'fas fa-coins', 'TOTAL_COINS', 1000, 250, 100, 'WEALTH'),
    ('rich_5000', 'Магнат', '5000 монет', 'fas fa-gem', 'TOTAL_COINS', 5000, 750, 250, 'WEALTH'),
    ('rich_10000', 'Миллионер', '10000 монет', 'fas fa-chest', 'TOTAL_COINS', 10000, 1500, 500, 'WEALTH'),
    
    -- Специальные достижения
    ('early_bird', 'Жаворонок', 'Выполнить задачу до 7 утра', 'fas fa-sun', 'EARLY_TASK', 1, 100, 50, 'SPECIAL'),
    ('night_owl', 'Сова', 'Выполнить задачу после 23:00', 'fas fa-moon', 'NIGHT_TASK', 1, 100, 50, 'SPECIAL'),
    ('weekend_warrior', 'Выходного дня', 'Выполнить 5 задач в выходные', 'fas fa-calendar-weekend', 'WEEKEND_TASKS', 5, 300, 100, 'SPECIAL'),
    ('perfectionist', 'Перфекционист', 'Выполнить все задачи за день', 'fas fa-check-circle', 'PERFECT_DAY', 1, 500, 200, 'SPECIAL'),
    ('comeback', 'Возвращение', 'Вернуть серию после провала', 'fas fa-phoenix-framework', 'COMEBACK', 1, 400, 150, 'SPECIAL'),
    ('collector', 'Коллекционер', 'Купить 10 предметов', 'fas fa-shopping-cart', 'ITEMS_OWNED', 10, 300, 100, 'SPECIAL');

-- ============================================
-- ЧАСТЬ 2: Предметы магазина (Shop Items)
-- ============================================

-- Очищаем таблицу (опционально)
-- DELETE FROM shop_items;

-- Сбрасываем счетчик ID
-- ALTER SEQUENCE shop_items_id_seq RESTART WITH 1;

INSERT INTO shop_items (code, name, description, item_type, rarity, price_coins, price_gems, icon, level_requirement, bonus_xp, bonus_coins) VALUES
    -- Оружие (Weapons)
    ('wooden_sword', 'Деревянный меч', 'Простой меч для новичков. +5 к атаке.', 'WEAPON', 'COMMON', 100, 0, 'fas fa-sword', 1, 0, 0),
    ('iron_sword', 'Железный меч', 'Надежный клинок из железа. +15 к атаке.', 'WEAPON', 'UNCOMMON', 500, 0, 'fas fa-sword', 5, 0, 0),
    ('steel_sword', 'Стальной меч', 'Качественный клинок. +25 к атаке.', 'WEAPON', 'RARE', 1000, 0, 'fas fa-sword', 10, 5, 3),
    ('magic_blade', 'Магический клинок', 'Зачарованное оружие. +40 к атаке.', 'WEAPON', 'EPIC', 2500, 30, 'fas fa-khanda', 15, 10, 5),
    ('dragon_slayer', 'Убийца драконов', 'Легендарный меч. +70 к атаке.', 'WEAPON', 'LEGENDARY', 5000, 80, 'fas fa-fire', 20, 15, 8),
    ('phoenix_blade', 'Клинок феникса', 'Оружие с силой возрождения. +100 к атаке.', 'WEAPON', 'MYTHIC', 10000, 150, 'fas fa-dragon', 25, 20, 10),
    
    -- Броня (Armor)
    ('cloth_armor', 'Тканая броня', 'Легкая защита. +10 к защите.', 'ARMOR', 'COMMON', 150, 0, 'fas fa-vest', 1, 0, 0),
    ('leather_armor', 'Кожаная броня', 'Гибкая защита. +20 к защите.', 'ARMOR', 'UNCOMMON', 600, 0, 'fas fa-vest-patches', 5, 0, 0),
    ('chainmail', 'Кольчуга', 'Крепкая броня. +35 к защите.', 'ARMOR', 'RARE', 1200, 0, 'fas fa-shield-alt', 10, 5, 3),
    ('plate_armor', 'Латная броня', 'Тяжелая защита. +55 к защите.', 'ARMOR', 'EPIC', 3000, 40, 'fas fa-shield-virus', 15, 10, 5),
    ('dragon_scale', 'Чешуя дракона', 'Мифическая защита. +85 к защите.', 'ARMOR', 'LEGENDARY', 6000, 100, 'fas fa-dragon', 20, 15, 8),
    
    -- Шлемы (Helmets)
    ('cloth_cap', 'Тканая шапка', 'Простая защита головы. +5 к защите.', 'HELMET', 'COMMON', 80, 0, 'fas fa-hat-cowboy-side', 1, 0, 0),
    ('iron_helm', 'Железный шлем', 'Надежный шлем. +15 к защите.', 'HELMET', 'UNCOMMON', 400, 0, 'fas fa-helmet-safety', 5, 0, 0),
    ('knight_helm', 'Рыцарский шлем', 'Шлем рыцаря. +25 к защите.', 'HELMET', 'RARE', 900, 0, 'fas fa-user-shield', 10, 5, 3),
    ('crown', 'Корона', 'Корона правителя. +40 к защите, +10 к харизме.', 'HELMET', 'LEGENDARY', 4500, 70, 'fas fa-crown', 18, 15, 8),
    
    -- Аксессуары (Accessories)
    ('bronze_ring', 'Бронзовое кольцо', 'Простое украшение. +5 к удаче.', 'ACCESSORY', 'COMMON', 200, 0, 'fas fa-ring', 1, 0, 0),
    ('silver_amulet', 'Серебряный амулет', 'Защитный амулет. +10 к защите.', 'ACCESSORY', 'UNCOMMON', 700, 0, 'fas fa-gem', 5, 0, 0),
    ('gold_necklace', 'Золотое ожерелье', 'Богатое украшение. +20 к удаче.', 'ACCESSORY', 'RARE', 1500, 20, 'fas fa-chain', 10, 5, 3),
    ('archmage_ring', 'Кольцо архимага', 'Магическое кольцо. +30 к интеллекту.', 'ACCESSORY', 'EPIC', 3500, 50, 'fas fa-hat-wizard', 15, 10, 5),
    ('phoenix_feather', 'Перо феникса', 'Легендарный артефакт. +50 к воскрешению.', 'ACCESSORY', 'MYTHIC', 8000, 120, 'fas fa-feather-alt', 22, 20, 10),
    
    -- Скины аватара (Avatar Skins)
    ('summer_outfit', 'Летний костюм', 'Легкая одежда для отдыха.', 'AVATAR_SKIN', 'UNCOMMON', 600, 10, 'fas fa-tshirt', 5, 0, 0),
    ('winter_cloak', 'Зимний плащ', 'Теплый плащ.', 'AVATAR_SKIN', 'RARE', 1200, 20, 'fas fa-mitten', 10, 5, 3),
    ('royal_armor', 'Королевская броня', 'Роскошная броня правителя.', 'AVATAR_SKIN', 'LEGENDARY', 5000, 80, 'fas fa-chess-king', 20, 15, 8),
    ('shadow_suit', 'Костюм тени', 'Одежда ассасина.', 'AVATAR_SKIN', 'EPIC', 3000, 45, 'fas fa-user-ninja', 15, 10, 5),
    
    -- Эмоции (Emotes)
    ('emote_wave', 'Приветствие', 'Машите рукой другим игрокам.', 'EMOTE', 'COMMON', 50, 0, 'fas fa-hand-wave', 1, 0, 0),
    ('emote_thumbs_up', 'Класс!', 'Покажите большой палец вверх.', 'EMOTE', 'COMMON', 50, 0, 'fas fa-thumbs-up', 1, 0, 0),
    ('emote_dance', 'Танец победы', 'Праздничный танец.', 'EMOTE', 'UNCOMMON', 300, 5, 'fas fa-person-running', 5, 0, 0),
    ('emote_laugh', 'Громкий смех', 'Смейтесь от души!', 'EMOTE', 'RARE', 800, 15, 'fas fa-face-laugh', 10, 0, 0),
    ('emote_clap', 'Аплодисменты', 'Хлопайте в ладоши.', 'EMOTE', 'UNCOMMON', 400, 8, 'fas fa-hands-clapping', 7, 0, 0),
    
    -- Фоны (Backgrounds)
    ('bg_forest', 'Лесной фон', 'Умиротворяющий лес.', 'BACKGROUND', 'COMMON', 100, 0, 'fas fa-tree', 1, 0, 0),
    ('bg_mountain', 'Горный пейзаж', 'Величественные горы.', 'BACKGROUND', 'UNCOMMON', 400, 5, 'fas fa-mountain', 8, 0, 0),
    ('bg_ocean', 'Океанский берег', 'Спокойный океан.', 'BACKGROUND', 'RARE', 900, 15, 'fas fa-water', 12, 5, 3),
    ('bg_space', 'Космос', 'Бескрайняя вселенная.', 'BACKGROUND', 'EPIC', 2000, 30, 'fas fa-rocket', 15, 10, 5),
    ('bg_fantasy', 'Фэнтези мир', 'Волшебная страна.', 'BACKGROUND', 'LEGENDARY', 4000, 60, 'fas fa-dungeon', 20, 15, 8),
    
    -- Усиления (Power-ups)
    ('xp_boost_1h', 'Ускоритель XP (1ч)', '+50% к опыту на 1 час.', 'POWERUP', 'UNCOMMON', 200, 5, 'fas fa-stopwatch', 1, 0, 0),
    ('xp_boost_24h', 'Ускоритель XP (24ч)', '+50% к опыту на 24 часа.', 'POWERUP', 'RARE', 1500, 25, 'fas fa-hourglass-half', 10, 0, 0),
    ('coin_boost_1h', 'Ускоритель монет (1ч)', '+50% к монетам на 1 час.', 'POWERUP', 'UNCOMMON', 200, 5, 'fas fa-coins', 1, 0, 0),
    ('lucky_charm', 'Талисман удачи', 'Постоянно увеличивает удачу.', 'POWERUP', 'RARE', 1500, 25, 'fas fa-horseshoe', 12, 5, 3),
    ('focus_potion', 'Зелье фокуса', '+100% к концентрации на 30 мин.', 'POWERUP', 'EPIC', 800, 15, 'fas fa-flask', 8, 0, 0),
    
    -- Темы оформления (Themes)
    ('theme_dark', 'Темная тема', 'Классическая темная тема.', 'THEME', 'COMMON', 100, 0, 'fas fa-moon', 1, 0, 0),
    ('theme_light', 'Светлая тема', 'Классическая светлая тема.', 'THEME', 'COMMON', 100, 0, 'fas fa-sun', 1, 0, 0),
    ('theme_nature', 'Природная тема', 'Зеленые оттенки природы.', 'THEME', 'UNCOMMON', 500, 10, 'fas fa-leaf', 5, 0, 0),
    ('theme_cyberpunk', 'Киберпанк', 'Неоновый футуризм.', 'THEME', 'EPIC', 2500, 40, 'fas fa-robot', 15, 10, 5),
    ('theme_magical', 'Магическая тема', 'Волшебные эффекты.', 'THEME', 'LEGENDARY', 5000, 80, 'fas fa-wand-magic-sparkles', 20, 15, 8);

-- ============================================
-- ЧАСТЬ 3: Проверка результатов
-- ============================================

-- Показать количество достижений по категориям
SELECT 
    category,
    COUNT(*) as achievement_count,
    SUM(reward_xp) as total_xp_reward,
    SUM(reward_coins) as total_coins_reward
FROM achievements
GROUP BY category
ORDER BY total_xp_reward DESC;

-- Показать предметы по типам и редкости
SELECT 
    item_type,
    rarity,
    COUNT(*) as item_count,
    AVG(price_coins) as avg_price_coins,
    AVG(price_gems) as avg_price_gems
FROM shop_items
GROUP BY item_type, rarity
ORDER BY 
    CASE item_type
        WHEN 'WEAPON' THEN 1
        WHEN 'ARMOR' THEN 2
        WHEN 'HELMET' THEN 3
        WHEN 'ACCESSORY' THEN 4
        WHEN 'AVATAR_SKIN' THEN 5
        WHEN 'EMOTE' THEN 6
        WHEN 'BACKGROUND' THEN 7
        WHEN 'POWERUP' THEN 8
        WHEN 'THEME' THEN 9
        ELSE 10
    END,
    CASE rarity
        WHEN 'COMMON' THEN 1
        WHEN 'UNCOMMON' THEN 2
        WHEN 'RARE' THEN 3
        WHEN 'EPIC' THEN 4
        WHEN 'LEGENDARY' THEN 5
        WHEN 'MYTHIC' THEN 6
    END;

-- Итоговая статистика
SELECT 
    'Достижения' as category,
    COUNT(*) as total_count
FROM achievements
UNION ALL
SELECT 
    'Предметы',
    COUNT(*)
FROM shop_items;
