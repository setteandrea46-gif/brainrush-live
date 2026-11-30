UPDATE football_player
SET birth_date = date(CAST(birth_date AS INTEGER) / 1000, 'unixepoch')
WHERE birth_date IS NOT NULL AND birth_date NOT LIKE '____-__-__';
