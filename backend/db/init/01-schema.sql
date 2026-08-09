-- Streamlix database schema (PostgreSQL)
-- Mirrors the JPA entities in com.netflixclone.model.
-- Run manually with: psql -U netflix_user -d netflixdb -f 01-schema.sql

CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS movies (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(200)  NOT NULL,
    description     VARCHAR(2000),
    poster_url      VARCHAR(500),
    backdrop_url    VARCHAR(500),
    video_url       VARCHAR(500),
    category        VARCHAR(100)  NOT NULL,
    genre           VARCHAR(100),
    release_year    INTEGER,
    rating          DOUBLE PRECISION,
    duration        INTEGER,
    maturity_rating VARCHAR(10),
    featured        BOOLEAN NOT NULL DEFAULT FALSE
);

-- Many-to-many join table backing User.watchlist
CREATE TABLE IF NOT EXISTS watchlist (
    user_id  BIGINT NOT NULL REFERENCES users(id)  ON DELETE CASCADE,
    movie_id BIGINT NOT NULL REFERENCES movies(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, movie_id)
);

-- Indexes for the access patterns the API actually uses
CREATE INDEX IF NOT EXISTS idx_movies_category ON movies (category);
CREATE INDEX IF NOT EXISTS idx_movies_genre    ON movies (genre);
CREATE INDEX IF NOT EXISTS idx_movies_featured ON movies (featured) WHERE featured = TRUE;
CREATE INDEX IF NOT EXISTS idx_watchlist_user   ON watchlist (user_id);
