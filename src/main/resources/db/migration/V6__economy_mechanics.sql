-- Создание таблицы ежедневных бонусов
CREATE TABLE daily_bonuses (
    id BIGSERIAL PRIMARY KEY,
    day_number INTEGER NOT NULL,
    coins_reward INTEGER NOT NULL,
    xp_reward INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- Создание таблицы рецептов крафта
CREATE TABLE crafting_recipes (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    result_item_id BIGINT NOT NULL,
    result_quantity INTEGER NOT NULL DEFAULT 1,
    required_level INTEGER NOT NULL DEFAULT 1,
    experience_reward INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL
);

-- Создание таблицы ингредиентов крафта
CREATE TABLE crafting_ingredients (
    id BIGSERIAL PRIMARY KEY,
    recipe_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    required_quantity INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_crafting_ingredient_recipe FOREIGN KEY (recipe_id) REFERENCES crafting_recipes(id)
);

-- Создание таблицы аукционов
CREATE TABLE auctions (
    id BIGSERIAL PRIMARY KEY,
    item_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    start_price INTEGER NOT NULL,
    current_price INTEGER NOT NULL,
    bidder_id BIGINT,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_auction_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    CONSTRAINT fk_auction_bidder FOREIGN KEY (bidder_id) REFERENCES users(id)
);

-- Создание таблицы подписок пользователей
CREATE TABLE user_subscriptions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    renewal_enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_user_subscription_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Добавление новых колонок в таблицу пользователей
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS current_streak INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS last_login_date DATE,
ADD COLUMN IF NOT EXISTS is_premium BOOLEAN DEFAULT false;

-- Создание индексов для производительности
CREATE INDEX idx_daily_bonuses_day ON daily_bonuses(day_number);
CREATE INDEX idx_crafting_recipes_result ON crafting_recipes(result_item_id);
CREATE INDEX idx_crafting_ingredients_recipe ON crafting_ingredients(recipe_id);
CREATE INDEX idx_auctions_owner ON auctions(owner_id);
CREATE INDEX idx_auctions_status_end ON auctions(status, end_time);
CREATE INDEX idx_auctions_current_price ON auctions(current_price);
CREATE INDEX idx_user_subscriptions_user ON user_subscriptions(user_id);
CREATE INDEX idx_user_subscriptions_status ON user_subscriptions(status);
CREATE INDEX idx_user_subscriptions_end_date ON user_subscriptions(end_date);

-- Комментарии к колонкам
COMMENT ON COLUMN users.current_streak IS 'Текущая серия дней входа';
COMMENT ON COLUMN users.last_login_date IS 'Дата последнего входа в систему';
COMMENT ON COLUMN users.is_premium IS 'Флаг премиум-статуса пользователя';

COMMENT ON COLUMN daily_bonuses.day_number IS 'Номер дня в серии (1-7)';
COMMENT ON COLUMN daily_bonuses.coins_reward IS 'Награда монетами за день';
COMMENT ON COLUMN daily_bonuses.xp_reward IS 'Награда опытом за день';

COMMENT ON COLUMN crafting_recipes.result_quantity IS 'Количество получаемых предметов';
COMMENT ON COLUMN crafting_recipes.required_level IS 'Минимальный уровень для крафта';
COMMENT ON COLUMN crafting_recipes.experience_reward IS 'Опыт за создание предмета';

COMMENT ON COLUMN auctions.start_price IS 'Стартовая цена лота';
COMMENT ON COLUMN auctions.current_price IS 'Текущая цена лота';
COMMENT ON COLUMN auctions.end_time IS 'Время окончания аукциона';

COMMENT ON COLUMN user_subscriptions.type IS 'Тип подписки: BASIC, PREMIUM, VIP';
COMMENT ON COLUMN user_subscriptions.renewal_enabled IS 'Автоматическое продление подписки';