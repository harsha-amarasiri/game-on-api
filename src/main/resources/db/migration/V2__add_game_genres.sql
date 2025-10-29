CREATE TABLE go_game_genres
(
    game_id BIGINT      NOT NULL,
    genre   VARCHAR(50) NOT NULL,
    CONSTRAINT fk_game_genres_game_id
        FOREIGN KEY (game_id)
            REFERENCES go_games(id)
            ON DELETE CASCADE
);

CREATE INDEX game_genres_game_id_idx ON go_game_genres (game_id);