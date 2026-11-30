ALTER TABLE question ADD COLUMN game_mode TEXT NOT NULL DEFAULT 'MATH_CHALLENGE';
ALTER TABLE question ADD COLUMN content_id TEXT;
ALTER TABLE question ADD COLUMN alternatives_json TEXT NOT NULL DEFAULT '[]';
ALTER TABLE question ADD COLUMN public_payload_json TEXT NOT NULL DEFAULT '{}';
ALTER TABLE question ADD COLUMN reveal_payload_json TEXT NOT NULL DEFAULT '{}';
ALTER TABLE question ADD COLUMN asset_path TEXT;
ALTER TABLE question ADD COLUMN source_name TEXT;
ALTER TABLE question ADD COLUMN source_url TEXT;
ALTER TABLE game_round ADD COLUMN game_mode TEXT NOT NULL DEFAULT 'MATH_CHALLENGE';

CREATE TABLE game_configuration (
  id INTEGER PRIMARY KEY CHECK (id = 1),
  active_modes_json TEXT NOT NULL,
  pending_modes_json TEXT,
  rotation_strategy TEXT NOT NULL,
  block_size INTEGER NOT NULL,
  weights_json TEXT NOT NULL,
  schedule_json TEXT NOT NULL,
  timezone TEXT NOT NULL,
  minimum_repeat_gap INTEGER NOT NULL,
  adaptive_difficulty INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL
);

INSERT INTO game_configuration(id, active_modes_json, rotation_strategy, block_size, weights_json, schedule_json, timezone, minimum_repeat_gap, updated_at)
VALUES(1, '["MATH_CHALLENGE"]', 'SEQUENTIAL', 1,
  '{"MATH_CHALLENGE":100,"GUESS_THE_FLAG":0,"GUESS_THE_CAREER":0,"GUESS_THE_PLAYER":0,"GUESS_THE_CLUB":0}',
  '[]', 'Europe/Rome', 30, 0);

CREATE TABLE country (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  iso2 TEXT NOT NULL UNIQUE,
  iso3 TEXT,
  name_en TEXT NOT NULL,
  name_it TEXT NOT NULL,
  alternative_names_json TEXT NOT NULL,
  continent TEXT NOT NULL,
  capital TEXT NOT NULL,
  difficulty TEXT NOT NULL,
  flag_asset_path TEXT NOT NULL,
  source_name TEXT NOT NULL,
  source_url TEXT NOT NULL,
  asset_source_url TEXT NOT NULL,
  asset_license TEXT NOT NULL,
  active INTEGER NOT NULL DEFAULT 1,
  last_verified_at INTEGER NOT NULL
);
CREATE INDEX idx_country_continent_difficulty ON country(continent, difficulty, active);

CREATE TABLE football_player (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  external_id TEXT NOT NULL UNIQUE,
  full_name TEXT NOT NULL,
  display_name TEXT NOT NULL,
  surname TEXT,
  nicknames_json TEXT NOT NULL DEFAULT '[]',
  alternative_answers_json TEXT NOT NULL DEFAULT '[]',
  birth_date TEXT,
  nationality TEXT,
  position TEXT,
  active_player INTEGER NOT NULL DEFAULT 0,
  legend INTEGER NOT NULL DEFAULT 0,
  difficulty TEXT NOT NULL,
  photo_asset_id INTEGER REFERENCES media_asset(id),
  source_name TEXT NOT NULL,
  source_url TEXT NOT NULL,
  verified INTEGER NOT NULL DEFAULT 0,
  enabled INTEGER NOT NULL DEFAULT 1,
  last_verified_at INTEGER NOT NULL
);
CREATE INDEX idx_football_player_filters ON football_player(difficulty, position, active_player, verified, enabled);

CREATE TABLE football_club (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  external_id TEXT NOT NULL UNIQUE,
  official_name TEXT NOT NULL,
  short_name TEXT NOT NULL,
  alternative_names_json TEXT NOT NULL DEFAULT '[]',
  country TEXT,
  league TEXT,
  difficulty TEXT NOT NULL,
  crest_asset_id INTEGER REFERENCES media_asset(id),
  source_name TEXT NOT NULL,
  source_url TEXT NOT NULL,
  verified INTEGER NOT NULL DEFAULT 0,
  enabled INTEGER NOT NULL DEFAULT 1,
  last_verified_at INTEGER NOT NULL
);
CREATE INDEX idx_football_club_filters ON football_club(country, league, difficulty, verified, enabled);

CREATE TABLE career_entry (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  player_id INTEGER NOT NULL REFERENCES football_player(id),
  club_id INTEGER NOT NULL REFERENCES football_club(id),
  start_year INTEGER,
  end_year INTEGER,
  start_season TEXT,
  end_season TEXT,
  sequence_number INTEGER NOT NULL,
  loan INTEGER NOT NULL DEFAULT 0,
  reserve_team INTEGER NOT NULL DEFAULT 0,
  appearances INTEGER,
  goals INTEGER,
  source_name TEXT NOT NULL,
  source_url TEXT NOT NULL,
  verification_status TEXT NOT NULL,
  UNIQUE(player_id, sequence_number)
);
CREATE INDEX idx_career_player_sequence ON career_entry(player_id, sequence_number);

CREATE TABLE media_asset (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  asset_key TEXT NOT NULL UNIQUE,
  asset_type TEXT NOT NULL,
  local_path TEXT NOT NULL,
  original_url TEXT,
  author TEXT,
  license TEXT NOT NULL,
  attribution TEXT,
  format TEXT NOT NULL,
  width INTEGER,
  height INTEGER,
  sha256 TEXT,
  availability_status TEXT NOT NULL,
  last_checked_at INTEGER NOT NULL
);

CREATE TABLE content_usage_history (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  game_mode TEXT NOT NULL,
  content_id TEXT NOT NULL,
  round_id INTEGER REFERENCES game_round(id),
  used_at INTEGER NOT NULL
);
CREATE INDEX idx_content_history_lookup ON content_usage_history(content_id, used_at DESC);

CREATE TABLE player_mode_statistics (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  player_id INTEGER NOT NULL REFERENCES player(id),
  game_mode TEXT NOT NULL,
  total_xp INTEGER NOT NULL DEFAULT 0,
  answers INTEGER NOT NULL DEFAULT 0,
  correct_answers INTEGER NOT NULL DEFAULT 0,
  wins INTEGER NOT NULL DEFAULT 0,
  current_streak INTEGER NOT NULL DEFAULT 0,
  best_streak INTEGER NOT NULL DEFAULT 0,
  last_participation_at INTEGER,
  UNIQUE(player_id, game_mode)
);
CREATE INDEX idx_mode_statistics_ranking ON player_mode_statistics(game_mode, total_xp DESC);

CREATE TABLE player_answer_new (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER NOT NULL REFERENCES game_round(id),
  player_id INTEGER NOT NULL REFERENCES player(id),
  message_id TEXT NOT NULL UNIQUE,
  raw_answer TEXT NOT NULL,
  normalized_answer TEXT,
  correct INTEGER NOT NULL,
  received_at INTEGER NOT NULL,
  response_millis INTEGER,
  awarded_xp INTEGER NOT NULL DEFAULT 0
);
INSERT INTO player_answer_new(id,round_id,player_id,message_id,raw_answer,normalized_answer,correct,received_at,response_millis,awarded_xp)
SELECT id,round_id,player_id,message_id,raw_answer,normalized_answer,correct,received_at,response_millis,awarded_xp FROM player_answer;
DROP TABLE player_answer;
ALTER TABLE player_answer_new RENAME TO player_answer;
CREATE INDEX idx_answer_round_correct ON player_answer(round_id, correct, received_at);
CREATE INDEX idx_answer_round_player ON player_answer(round_id, player_id);

