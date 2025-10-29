ALTER TABLE go_games
    ADD CONSTRAINT uk_game_title UNIQUE (title, deleted);