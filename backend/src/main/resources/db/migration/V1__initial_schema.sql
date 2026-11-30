CREATE TABLE player (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  external_id TEXT NOT NULL,
  display_name TEXT NOT NULL,
  source TEXT NOT NULL,
  banned INTEGER NOT NULL DEFAULT 0,
  created_at TEXT NOT NULL,
  last_seen_at TEXT NOT NULL,
  UNIQUE(external_id, source)
);

CREATE TABLE game_session (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  public_id TEXT NOT NULL UNIQUE,
  mode TEXT NOT NULL,
  status TEXT NOT NULL,
  started_at TEXT NOT NULL,
  ended_at TEXT,
  current_round_number INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE question (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  category TEXT NOT NULL,
  difficulty TEXT NOT NULL,
  prompt TEXT NOT NULL,
  answer TEXT NOT NULL,
  explanation TEXT NOT NULL,
  signature TEXT NOT NULL,
  structured_json TEXT NOT NULL,
  created_at TEXT NOT NULL
);
CREATE INDEX idx_question_signature ON question(signature);

CREATE TABLE game_round (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  session_id INTEGER NOT NULL REFERENCES game_session(id),
  question_id INTEGER NOT NULL REFERENCES question(id),
  round_number INTEGER NOT NULL,
  state TEXT NOT NULL,
  special_event TEXT NOT NULL,
  started_at TEXT NOT NULL,
  answer_opened_at TEXT,
  answer_closes_at TEXT,
  ended_at TEXT,
  UNIQUE(session_id, round_number)
);

CREATE TABLE player_answer (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER NOT NULL REFERENCES game_round(id),
  player_id INTEGER NOT NULL REFERENCES player(id),
  message_id TEXT NOT NULL UNIQUE,
  raw_answer TEXT NOT NULL,
  normalized_answer TEXT,
  correct INTEGER NOT NULL,
  received_at TEXT NOT NULL,
  response_millis INTEGER,
  awarded_xp INTEGER NOT NULL DEFAULT 0,
  UNIQUE(round_id, player_id)
);
CREATE INDEX idx_answer_round_correct ON player_answer(round_id, correct, received_at);

CREATE TABLE score_event (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER NOT NULL REFERENCES game_round(id),
  player_id INTEGER NOT NULL REFERENCES player(id),
  event_type TEXT NOT NULL,
  points INTEGER NOT NULL,
  created_at TEXT NOT NULL,
  UNIQUE(round_id, player_id, event_type)
);

CREATE TABLE player_statistics (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  player_id INTEGER NOT NULL UNIQUE REFERENCES player(id),
  total_xp INTEGER NOT NULL DEFAULT 0,
  games INTEGER NOT NULL DEFAULT 0,
  correct_answers INTEGER NOT NULL DEFAULT 0,
  wrong_answers INTEGER NOT NULL DEFAULT 0,
  wins INTEGER NOT NULL DEFAULT 0,
  current_streak INTEGER NOT NULL DEFAULT 0,
  best_streak INTEGER NOT NULL DEFAULT 0,
  total_response_millis INTEGER NOT NULL DEFAULT 0,
  last_participation_at TEXT
);

CREATE TABLE achievement (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  code TEXT NOT NULL UNIQUE,
  name TEXT NOT NULL,
  description TEXT NOT NULL
);

CREATE TABLE player_achievement (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  player_id INTEGER NOT NULL REFERENCES player(id),
  achievement_id INTEGER NOT NULL REFERENCES achievement(id),
  awarded_at TEXT NOT NULL,
  UNIQUE(player_id, achievement_id)
);

CREATE TABLE game_settings (
  setting_key TEXT PRIMARY KEY,
  setting_value TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE processed_chat_message (
  message_id TEXT PRIMARY KEY,
  source TEXT NOT NULL,
  processed_at TEXT NOT NULL
);
CREATE INDEX idx_processed_at ON processed_chat_message(processed_at);

INSERT INTO achievement(code, name, description) VALUES
('FIRST_WIN', 'First Win', 'Win your first round'),
('SPEED_MASTER', 'Speed Master', 'Answer correctly in under three seconds'),
('PERFECT_STREAK', 'Perfect Streak', 'Reach a ten-answer streak'),
('MATH_GENIUS', 'Math Genius', 'Reach level 20'),
('GOLDEN_WINNER', 'Golden Winner', 'Win a Golden Round'),
('DAILY_CHAMPION', 'Daily Champion', 'Finish first on the daily leaderboard'),
('WEEKLY_CHAMPION', 'Weekly Champion', 'Finish first on the weekly leaderboard');
