-- Схема для pddMacOsQwiz: финальное состояние миграций pddTelegBot
-- (V1__init_schema + V3__store_question_images + V4__drop_image_path),
-- только таблицы, используемые macOS-викториной.

CREATE TABLE IF NOT EXISTS pdd_question (
    id BIGSERIAL PRIMARY KEY,
    external_id VARCHAR(64) NOT NULL,
    title VARCHAR(255),
    ticket_number INTEGER,
    ticket_category VARCHAR(16) NOT NULL,
    question_text TEXT NOT NULL,
    correct_answer TEXT,
    answer_tip TEXT,
    topics TEXT,
    image_data BYTEA,
    image_media_type VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_pdd_question_category ON pdd_question(ticket_category);
CREATE INDEX IF NOT EXISTS idx_pdd_question_external ON pdd_question(external_id);

CREATE TABLE IF NOT EXISTS pdd_answer_option (
    id BIGSERIAL PRIMARY KEY,
    question_id BIGINT NOT NULL REFERENCES pdd_question(id) ON DELETE CASCADE,
    option_index INTEGER NOT NULL,
    answer_text TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    UNIQUE(question_id, option_index)
);

CREATE INDEX IF NOT EXISTS idx_pdd_answer_option_question ON pdd_answer_option(question_id);
