CREATE TABLE users(
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()


);

CREATE TABLE urls (
                      id         BIGSERIAL PRIMARY KEY,
                      real_url   VARCHAR(2048) NOT NULL,
                      short_url  VARCHAR(16)   NOT NULL UNIQUE,
                      user_id    BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                      created_at TIMESTAMP     NOT NULL DEFAULT now(),
                      CONSTRAINT uq_urls_user_real UNIQUE (user_id, real_url)
);