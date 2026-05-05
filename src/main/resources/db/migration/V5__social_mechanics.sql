-- Создание таблицы гильдий
CREATE TABLE guilds (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(500),
    icon_url VARCHAR(200),
    level INTEGER NOT NULL DEFAULT 1,
    current_xp INTEGER NOT NULL DEFAULT 0,
    total_xp INTEGER NOT NULL DEFAULT 0,
    member_count INTEGER NOT NULL DEFAULT 0,
    max_members INTEGER NOT NULL DEFAULT 50,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    leader_id BIGINT NOT NULL,
    CONSTRAINT fk_guild_leader FOREIGN KEY (leader_id) REFERENCES users(id)
);

-- Создание таблицы участников гильдий
CREATE TABLE guild_members (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    guild_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    join_date TIMESTAMP NOT NULL,
    tasks_completed INTEGER DEFAULT 0,
    total_xp_earned INTEGER DEFAULT 0,
    last_active TIMESTAMP,
    CONSTRAINT uk_guild_member UNIQUE (user_id, guild_id),
    CONSTRAINT fk_guild_member_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_guild_member_guild FOREIGN KEY (guild_id) REFERENCES guilds(id)
);

-- Создание таблицы PVP-соревнований
CREATE TABLE pvp_competitions (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,
    period VARCHAR(20) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- Создание таблицы участников PVP-соревнований
CREATE TABLE pvp_participants (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    competition_id BIGINT NOT NULL,
    score INTEGER NOT NULL DEFAULT 0,
    rank_position INTEGER,
    joined_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_pvp_participant UNIQUE (user_id, competition_id),
    CONSTRAINT fk_pvp_participant_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_pvp_participant_competition FOREIGN KEY (competition_id) REFERENCES pvp_competitions(id)
);

-- Создание таблицы тим-боссов
CREATE TABLE team_bosses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    icon_url VARCHAR(200),
    current_health INTEGER NOT NULL,
    max_health INTEGER NOT NULL,
    level INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL,
    stage INTEGER NOT NULL DEFAULT 1,
    total_stages INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    completed_at TIMESTAMP,
    reward_id BIGINT,
    CONSTRAINT fk_team_boss_reward FOREIGN KEY (reward_id) REFERENCES achievements(id)
);

-- Создание таблицы участников тим-боссов
CREATE TABLE team_boss_participants (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    boss_id BIGINT NOT NULL,
    damage_dealt INTEGER NOT NULL DEFAULT 0,
    participation_date TIMESTAMP NOT NULL,
    CONSTRAINT uk_team_boss_participant UNIQUE (user_id, boss_id),
    CONSTRAINT fk_team_boss_participant_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_team_boss_participant_boss FOREIGN KEY (boss_id) REFERENCES team_bosses(id)
);

-- Создание таблицы ленты активности
CREATE TABLE social_feed (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    content VARCHAR(1000),
    target_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL,
    is_public BOOLEAN NOT NULL DEFAULT true,
    CONSTRAINT fk_social_feed_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Добавление новых колонок в таблицу пользователей
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS guild_id BIGINT,
ADD COLUMN IF NOT EXISTS pvp_rating INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS last_shared_achievement TIMESTAMPTZ;

-- Добавление внешнего ключа для гильдии
ALTER TABLE users 
ADD CONSTRAINT fk_user_guild FOREIGN KEY (guild_id) REFERENCES guilds(id);

-- Создание индексов для производительности
CREATE INDEX idx_guilds_leader ON guilds(leader_id);
CREATE INDEX idx_guild_members_user ON guild_members(user_id);
CREATE INDEX idx_guild_members_guild ON guild_members(guild_id);
CREATE INDEX idx_pvp_competitions_period ON pvp_competitions(period);
CREATE INDEX idx_pvp_competitions_dates ON pvp_competitions(start_date, end_date);
CREATE INDEX idx_pvp_participants_competition ON pvp_participants(competition_id);
CREATE INDEX idx_pvp_participants_score ON pvp_participants(score DESC);
CREATE INDEX idx_team_bosses_status ON team_bosses(status);
CREATE INDEX idx_team_bosses_stage ON team_bosses(stage);
CREATE INDEX idx_team_boss_participants_boss ON team_boss_participants(boss_id);
CREATE INDEX idx_team_boss_participants_damage ON team_boss_participants(damage_dealt DESC);
CREATE INDEX idx_social_feed_user ON social_feed(user_id);
CREATE INDEX idx_social_feed_type ON social_feed(type);
CREATE INDEX idx_social_feed_created ON social_feed(created_at DESC);

-- Комментарии к колонкам
COMMENT ON COLUMN users.guild_id IS 'ID гильдии, в которой состоит пользователь';
COMMENT ON COLUMN users.pvp_rating IS 'Рейтинг пользователя в PVP-соревнованиях';
COMMENT ON COLUMN users.last_shared_achievement IS 'Дата и время последнего шеринга достижения';

COMMENT ON COLUMN guilds.name IS 'Название гильдии';
COMMENT ON COLUMN guilds.description IS 'Описание гильдии';
COMMENT ON COLUMN guilds.icon_url IS 'URL иконки гильдии';
COMMENT ON COLUMN guilds.member_count IS 'Текущее количество участников';
COMMENT ON COLUMN guilds.max_members IS 'Максимальное количество участников';

COMMENT ON COLUMN pvp_competitions.type IS 'Тип соревнования: TASKS_COMPLETED, XP_EARNED и т.д.';
COMMENT ON COLUMN pvp_competitions.period IS 'Период соревнования: WEEKLY, MONTHLY';

COMMENT ON COLUMN team_bosses.current_health IS 'Текущее здоровье босса';
COMMENT ON COLUMN team_bosses.max_health IS 'Максимальное здоровье босса';
COMMENT ON COLUMN team_bosses.status IS 'Статус босса: ACTIVE, DEFEATED';

COMMENT ON COLUMN social_feed.type IS 'Тип активности: ACHIEVEMENT_UNLOCKED, TASK_COMPLETED и т.д.';
COMMENT ON COLUMN social_feed.is_public IS 'Публичная ли запись в ленте';