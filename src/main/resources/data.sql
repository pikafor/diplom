-- ============================================
-- ТЕСТОВЫЕ ДАННЫЕ - Habit Completions, Shop Items, Achievements
-- Дата: 2026-04-01
-- Описание: Заполнение таблиц данными для тестирования
-- ============================================

-- ============================================
-- ЧАСТЬ 1: Habit Completions (Выполнения привычек)
-- ============================================

-- Найдем пользователя (предполагаем, что есть пользователь с id=1 или username='beluga')
-- Если пользователей нет, сначала создайте их через регистрацию

-- Получим ID первого пользователя
DO $$
DECLARE
    test_user_id BIGINT;
    test_habit_id BIGINT;
BEGIN
    -- Получаем ID первого пользователя
    SELECT id INTO test_user_id FROM users LIMIT 1;
    
    IF test_user_id IS NULL THEN
        RAISE NOTICE 'Пользователи не найдены. Пропускаем заполнение habit_completions.';
        RETURN;
    END IF;
    
    RAISE NOTICE 'Используем пользователя ID: %', test_user_id;
    
    -- ============================================
    -- Создаем несколько привычек для тестирования
    -- ============================================
    
    -- Привычка 1: Зарядка по утрам (DAILY)
    INSERT INTO habits (title, description, category, user_id, frequency, difficulty, target_count, current_streak, best_streak, reward_xp, reward_coins, is_active, start_date, reminder_time, total_completions, failed_count, created_at)
    VALUES 
        ('Утренняя зарядка', '15 минут зарядки каждый день', 'FITNESS', test_user_id, 'DAILY', 'MEDIUM', 1, 5, 10, 10, 5, TRUE, CURRENT_DATE - INTERVAL '30 days', '08:00', 25, 2, CURRENT_TIMESTAMP - INTERVAL '30 days')
    ON CONFLICT DO NOTHING
    RETURNING id INTO test_habit_id;
    
    -- Если привычка уже существует, получаем её ID
    IF test_habit_id IS NULL THEN
        SELECT id INTO test_habit_id FROM habits WHERE title = 'Утренняя зарядка' AND user_id = test_user_id;
    END IF;
    
    -- Заполняем выполнения за последние 30 дней (с пропусками)
    INSERT INTO habit_completions (habit_id, user_id, completed_date, count, created_at)
    SELECT 
        test_habit_id,
        test_user_id,
        CURRENT_DATE - generate_series(1, 30),
        1,
        CURRENT_TIMESTAMP - (generate_series(1, 30) || ' days')::interval
    WHERE generate_series <= 25; -- 25 выполнений из 30 дней
    
    -- ============================================
    -- Привычка 2: Чтение книг (WEEKLY)
    -- ============================================
    
    INSERT INTO habits (title, description, category, user_id, frequency, difficulty, target_count, current_streak, best_streak, reward_xp, reward_coins, is_active, start_date, total_completions, created_at)
    VALUES 
        ('Чтение книг', 'Читать 3 книги в неделю', 'READING', test_user_id, 'WEEKLY', 'HARD', 3, 3, 5, 20, 15, TRUE, CURRENT_DATE - INTERVAL '60 days', 12, CURRENT_TIMESTAMP - INTERVAL '60 days')
    ON CONFLICT DO NOTHING
    RETURNING id INTO test_habit_id;
    
    IF test_habit_id IS NULL THEN
        SELECT id INTO test_habit_id FROM habits WHERE title = 'Чтение книг' AND user_id = test_user_id;
    END IF;
    
    -- Выполнения за последние 12 недель
    INSERT INTO habit_completions (habit_id, user_id, completed_date, count, created_at)
    SELECT 
        test_habit_id,
        test_user_id,
        CURRENT_DATE - (n * 7),
        3, -- 3 книги в неделю
        CURRENT_TIMESTAMP - (n || ' weeks')::interval
    FROM generate_series(1, 12) AS n;
    
    -- ============================================
    -- Привычка 3: Пить воду (DAILY, multi-count)
    -- ============================================
    
    INSERT INTO habits (title, description, category, user_id, frequency, difficulty, target_count, current_streak, best_streak, reward_xp, reward_coins, is_active, start_date, reminder_time, total_completions, created_at)
    VALUES 
        ('Пить воду', '8 стаканов воды в день', 'HEALTH', test_user_id, 'DAILY', 'EASY', 8, 15, 21, 5, 3, TRUE, CURRENT_DATE - INTERVAL '90 days', '09:00', 180, CURRENT_TIMESTAMP - INTERVAL '90 days')
    ON CONFLICT DO NOTHING
    RETURNING id INTO test_habit_id;
    
    IF test_habit_id IS NULL THEN
        SELECT id INTO test_habit_id FROM habits WHERE title = 'Пить воду' AND user_id = test_user_id;
    END IF;
    
    -- Заполняем выполнения с разным количеством стаканов
    INSERT INTO habit_completions (habit_id, user_id, completed_date, count, created_at)
    SELECT 
        test_habit_id,
        test_user_id,
        CURRENT_DATE - d,
        CASE 
            WHEN d % 7 = 0 THEN 4 -- Каждый 7-й день только 4 стакана
            WHEN d % 5 = 0 THEN 6 -- Каждый 5-й день 6 стаканов
            ELSE 8 + (d % 3)      -- Обычно 8-10 стаканов
        END,
        CURRENT_TIMESTAMP - (d || ' days')::interval
    FROM generate_series(1, 90) AS d
    WHERE d % 2 = 0; -- Выполняли через день
    
    -- ============================================
    -- Привычка 4: Медитация (CUSTOM - Пн, Ср, Пт)
    -- ============================================
    
    INSERT INTO habits (title, description, category, user_id, frequency, difficulty, target_count, custom_days, current_streak, best_streak, reward_xp, reward_coins, is_active, start_date, total_completions, created_at)
    VALUES 
        ('Медитация', 'Медитация по понедельникам, средам и пятницам', 'MEDITATION', test_user_id, 'CUSTOM', 1, 1, ARRAY[1,3,5], 8, 12, 15, 10, TRUE, CURRENT_DATE - INTERVAL '45 days', 36, CURRENT_TIMESTAMP - INTERVAL '45 days')
    ON CONFLICT DO NOTHING
    RETURNING id INTO test_habit_id;
    
    IF test_habit_id IS NULL THEN
        SELECT id INTO test_habit_id FROM habits WHERE title = 'Медитация' AND user_id = test_user_id;
    END IF;
    
    -- Выполнения (примерно 3 раза в неделю)
    INSERT INTO habit_completions (habit_id, user_id, completed_date, count, created_at)
    SELECT 
        test_habit_id,
        test_user_id,
        CURRENT_DATE - d,
        1,
        CURRENT_TIMESTAMP - (d || ' days')::interval
    FROM generate_series(1, 45) AS d
    WHERE EXTRACT(DOW FROM (CURRENT_DATE - d)) IN (1, 3, 5); -- Пн=1, Ср=3, Пт=5
    
    -- ============================================
    -- Привычка 5: Финансовый учет (MONTHLY)
    -- ============================================
    
    INSERT INTO habits (title, description, category, user_id, frequency, difficulty, target_count, current_streak, best_streak, reward_xp, reward_coins, is_active, start_date, end_date, total_completions, created_at)
    VALUES 
        ('Финансовый отчет', 'Вести учет расходов ежемесячно', 'FINANCE', test_user_id, 'MONTHLY', 'MEDIUM', 1, 6, 6, 25, 20, TRUE, CURRENT_DATE - INTERVAL '180 days', CURRENT_DATE + INTERVAL '180 days', 6, CURRENT_TIMESTAMP - INTERVAL '180 days')
    ON CONFLICT DO NOTHING
    RETURNING id INTO test_habit_id;
    
    IF test_habit_id IS NULL THEN
        SELECT id INTO test_habit_id FROM habits WHERE title = 'Финансовый отчет' AND user_id = test_user_id;
    END IF;
    
    -- Ежемесячные выполнения
    INSERT INTO habit_completions (habit_id, user_id, completed_date, count, created_at)
    SELECT 
        test_habit_id,
        test_user_id,
        CURRENT_DATE - (n * 30),
        1,
        CURRENT_TIMESTAMP - (n || ' months')::interval
    FROM generate_series(1, 6) AS n;
    
    RAISE NOTICE 'Таблица habit_completions заполнена!';
END $$;

-- ============================================
-- ЧАСТЬ 2: Обновление Shop Items с характеристиками
-- ============================================

-- Обновляем существующие предметы с новыми характеристиками
UPDATE shop_items SET 
    rarity = CASE 
        WHEN price_coins < 500 THEN 'COMMON'
        WHEN price_coins >= 500 AND price_coins < 1000 THEN 'UNCOMMON'
        WHEN price_coins >= 1000 AND price_coins < 2500 THEN 'RARE'
        WHEN price_coins >= 2500 AND price_coins < 5000 THEN 'EPIC'
        WHEN price_coins >= 5000 AND price_coins < 10000 THEN 'LEGENDARY'
        ELSE 'MYTHIC'
    END,
    level_requirement = CASE 
        WHEN price_coins < 500 THEN 1
        WHEN price_coins >= 500 AND price_coins < 1000 THEN 5
        WHEN price_coins >= 1000 AND price_coins < 2500 THEN 10
        WHEN price_coins >= 2500 AND price_coins < 5000 THEN 15
        WHEN price_coins >= 5000 AND price_coins < 10000 THEN 20
        ELSE 25
    END,
    bonus_xp = CASE 
        WHEN price_coins >= 1000 AND price_coins < 2500 THEN 5
        WHEN price_coins >= 2500 AND price_coins < 5000 THEN 10
        WHEN price_coins >= 5000 AND price_coins < 10000 THEN 15
        WHEN price_coins >= 10000 THEN 20
        ELSE 0
    END,
    bonus_coins = CASE 
        WHEN price_coins >= 1000 AND price_coins < 2500 THEN 3
        WHEN price_coins >= 2500 AND price_coins < 5000 THEN 5
        WHEN price_coins >= 5000 AND price_coins < 10000 THEN 8
        WHEN price_coins >= 10000 THEN 10
        ELSE 0
    END
WHERE rarity IS NULL OR level_requirement IS NULL;

-- ============================================
-- ЧАСТЬ 3: Дополнительные предметы (если таблица пуста)
-- ============================================

INSERT INTO shop_items (code, name, description, item_type, rarity, price_coins, price_gems, icon, level_requirement, bonus_xp, bonus_coins)
SELECT * FROM (VALUES
    -- Оружие
    ('wooden_sword', 'Деревянный меч', 'Простой меч для новичков. +5 к атаке.', 'WEAPON', 'COMMON', 100, 0, 'fas fa-sword', 1, 0, 0),
    ('silver_blade', 'Серебряный клинок', 'Острый клинок из серебра. +35 к атаке.', 'WEAPON', 'RARE', 1800, 0, 'fas fa-sword', 12, 5, 3),
    ('shadow_dagger', 'Кинжал тени', 'Быстрый кинжал ассасина. +45 к атаке, +10 к криту.', 'WEAPON', 'EPIC', 3500, 50, 'fas fa-khanda', 18, 10, 5),
    ('phoenix_blade', 'Клинок феникса', 'Легендарное оружие с силой огня. +80 к атаке.', 'WEAPON', 'LEGENDARY', 8000, 100, 'fas fa-fire', 25, 15, 8),
    
    -- Броня
    ('cloth_robe', 'Тканая мантия', 'Легкая одежда мага. +8 к защите.', 'ARMOR', 'COMMON', 150, 0, 'fas fa-vest', 1, 0, 0),
    ('mithril_armor', 'Мифриловая броня', 'Невероятно легкая и прочная. +50 к защите.', 'ARMOR', 'LEGENDARY', 7500, 120, 'fas fa-shield-alt', 22, 15, 8),
    
    -- Шлемы
    ('iron_helm', 'Железный шлем', 'Надежная защита головы. +10 к защите.', 'HELMET', 'COMMON', 200, 0, 'fas fa-helmet-safety', 3, 0, 0),
    ('dragon_helm', 'Шлем дракона', 'Шлем из чешуи дракона. +40 к защите.', 'HELMET', 'EPIC', 4000, 60, 'fas fa-dragon', 20, 10, 5),
    
    -- Аксессуары
    ('bronze_ring', 'Бронзовое кольцо', 'Простое украшение. +5 к удаче.', 'ACCESSORY', 'COMMON', 250, 0, 'fas fa-ring', 2, 0, 0),
    ('archmage_amulet', 'Амулет архимага', 'Древний артефакт. +30 к интеллекту.', 'ACCESSORY', 'LEGENDARY', 9000, 150, 'fas fa-gem', 28, 20, 10),
    
    -- Скины аватара
    ('summer_outfit', 'Летний костюм', 'Легкая одежда для отдыха.', 'AVATAR_SKIN', 'UNCOMMON', 600, 10, 'fas fa-tshirt', 5, 0, 0),
    ('royal_armor', 'Королевская броня', 'Роскошная броня правителя.', 'AVATAR_SKIN', 'EPIC', 5000, 80, 'fas fa-crown', 20, 10, 5),
    
    -- Эмоции
    ('emote_wave', 'Приветствие', 'Машите рукой другим игрокам.', 'EMOTE', 'COMMON', 50, 0, 'fas fa-hand-wave', 1, 0, 0),
    ('emote_dance', 'Танец победы', 'Праздничный танец.', 'EMOTE', 'UNCOMMON', 300, 5, 'fas fa-person-running', 5, 0, 0),
    ('emote_laugh', 'Громкий смех', 'Смейтесь от души!', 'EMOTE', 'RARE', 800, 15, 'fas fa-face-laugh', 10, 0, 0),
    
    -- Фоны
    ('bg_forest', 'Лесной фон', 'Умиротворяющий лес.', 'BACKGROUND', 'COMMON', 100, 0, 'fas fa-tree', 1, 0, 0),
    ('bg_mountain', 'Горный пейзаж', 'Величественные горы.', 'BACKGROUND', 'UNCOMMON', 400, 5, 'fas fa-mountain', 8, 0, 0),
    ('bg_space', 'Космос', 'Бескрайняя вселенная.', 'BACKGROUND', 'RARE', 1200, 20, 'fas fa-rocket', 15, 5, 3),
    
    -- Усиления
    ('xp_boost_1h', 'Ускоритель XP (1ч)', '+50% к опыту на 1 час.', 'POWERUP', 'UNCOMMON', 200, 5, 'fas fa-stopwatch', 1, 0, 0),
    ('coin_boost_1h', 'Ускоритель монет (1ч)', '+50% к монетам на 1 час.', 'POWERUP', 'UNCOMMON', 200, 5, 'fas fa-coins', 1, 0, 0),
    ('lucky_charm', 'Талисман удачи', 'Постоянно увеличивает удачу.', 'POWERUP', 'RARE', 1500, 25, 'fas fa-horseshoe', 12, 5, 3)
) AS v(code, name, description, item_type, rarity, price_coins, price_gems, icon, level_requirement, bonus_xp, bonus_coins)
WHERE NOT EXISTS (SELECT 1 FROM shop_items WHERE code = v.code);

-- ============================================
-- ЧАСТЬ 4: Проверка результатов
-- ============================================

-- Показать количество записей
SELECT 'habit_completions' as table_name, COUNT(*) as row_count FROM habit_completions
UNION ALL
SELECT 'habits', COUNT(*) FROM habits
UNION ALL
SELECT 'shop_items', COUNT(*) FROM shop_items
UNION ALL
SELECT 'users', COUNT(*) FROM users;

-- Показать статистику по привычкам
SELECT 
    h.title,
    h.category,
    h.frequency,
    h.difficulty,
    COUNT(hc.id) as completions_count,
    h.current_streak,
    h.best_streak
FROM habits h
LEFT JOIN habit_completions hc ON h.id = hc.habit_id
GROUP BY h.id
ORDER BY completions_count DESC;

-- Показать предметы по редкости
SELECT 
    rarity,
    COUNT(*) as item_count,
    AVG(price_coins) as avg_price
FROM shop_items
GROUP BY rarity
ORDER BY 
    CASE rarity 
        WHEN 'COMMON' THEN 1
        WHEN 'UNCOMMON' THEN 2
        WHEN 'RARE' THEN 3
        WHEN 'EPIC' THEN 4
        WHEN 'LEGENDARY' THEN 5
        WHEN 'MYTHIC' THEN 6
    END;
