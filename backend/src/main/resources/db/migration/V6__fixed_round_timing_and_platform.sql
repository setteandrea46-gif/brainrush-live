UPDATE game_runtime_settings
SET countdown_seconds = 40,
    reveal_seconds = 5,
    grace_seconds = 0,
    difficulty = 'MEDIUM',
    updated_at = CAST(strftime('%s','now') AS INTEGER) * 1000;

CREATE TABLE live_platform_config (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    platform TEXT NOT NULL DEFAULT 'TIKTOK',
    updated_at INTEGER NOT NULL
);

INSERT INTO live_platform_config(id, platform, updated_at)
VALUES (1, 'TIKTOK', CAST(strftime('%s','now') AS INTEGER) * 1000);
