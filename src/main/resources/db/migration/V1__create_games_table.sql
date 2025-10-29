CREATE TABLE go_games
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY, -- primary key

    title            VARCHAR(100)  NOT NULL,
    description      VARCHAR(1000) NOT NULL,
    likes            INT           NOT NULL DEFAULT 0,
    status           VARCHAR(20)   NOT NULL,

    created_by       VARCHAR(255)  NOT NULL,            -- audit fields
    created_at       TIMESTAMP     NOT NULL,
    last_modified_by VARCHAR(255)  NOT NULL,
    last_modified_at TIMESTAMP     NOT NULL,
    version          BIGINT        NOT NULL DEFAULT 0,
    deleted          BOOLEAN       NOT NULL DEFAULT FALSE,


    CONSTRAINT chk_likes_positive CHECK (likes >= 0),   -- Constraints
    CONSTRAINT chk_status_valid CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);

CREATE INDEX idx_game_status ON go_games (status);
CREATE INDEX idx_game_deleted ON go_games (deleted);
CREATE INDEX idx_game_title ON go_games (title);
CREATE INDEX idx_game_created_at ON go_games (created_at);
CREATE INDEX idx_game_last_modified_at ON go_games (last_modified_at);
CREATE INDEX idx_game_likes ON go_games (likes);