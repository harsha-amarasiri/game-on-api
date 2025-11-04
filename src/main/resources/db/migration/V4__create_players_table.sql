CREATE TABLE go_players
(
    id               BIGINT PRIMARY KEY,
    username         VARCHAR(64)  NOT NULL UNIQUE,
    password         VARCHAR(64)  NOT NULL,
    email            VARCHAR(64)  NOT NULL UNIQUE,

    first_name       VARCHAR(100) NOT NULL,
    last_name        VARCHAR(100) NOT NULL,

    avatar_url       VARCHAR(500),

    enabled          BOOLEAN      NOT NULL DEFAULT TRUE,

    created_by       VARCHAR(255) NOT NULL, -- audit fields
    created_at       TIMESTAMP    NOT NULL,
    last_modified_by VARCHAR(255) NOT NULL,
    last_modified_at TIMESTAMP    NOT NULL,
    version          BIGINT       NOT NULL DEFAULT 0,

);

CREATE UNIQUE INDEX uk_players_username ON go_players (username);
CREATE UNIQUE INDEX uk_players_email ON go_players (email);
CREATE INDEX idx_players_enabled ON go_players (enabled);

CREATE INDEX idx_players_created_at ON go_players (created_by);


