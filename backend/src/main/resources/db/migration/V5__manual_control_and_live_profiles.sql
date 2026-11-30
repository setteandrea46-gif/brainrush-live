ALTER TABLE player ADD COLUMN profile_image_url TEXT;

CREATE TABLE game_runtime_settings (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    countdown_seconds INTEGER NOT NULL DEFAULT 20,
    reveal_seconds INTEGER NOT NULL DEFAULT 5,
    grace_seconds INTEGER NOT NULL DEFAULT 3,
    first_points INTEGER NOT NULL DEFAULT 7,
    second_points INTEGER NOT NULL DEFAULT 5,
    third_points INTEGER NOT NULL DEFAULT 3,
    other_points INTEGER NOT NULL DEFAULT 1,
    leaderboard_size INTEGER NOT NULL DEFAULT 5,
    show_wrong_answers INTEGER NOT NULL DEFAULT 1,
    show_profile_images INTEGER NOT NULL DEFAULT 1,
    audio_enabled INTEGER NOT NULL DEFAULT 1,
    difficulty TEXT NOT NULL DEFAULT 'MEDIUM',
    updated_at INTEGER NOT NULL
);

INSERT INTO game_runtime_settings(id, updated_at)
VALUES (1, CAST(strftime('%s','now') AS INTEGER) * 1000);

UPDATE game_configuration
SET active_modes_json = '["MATH_CHALLENGE"]',
    pending_modes_json = NULL,
    rotation_strategy = 'SEQUENTIAL',
    block_size = 1,
    schedule_json = '[]';
