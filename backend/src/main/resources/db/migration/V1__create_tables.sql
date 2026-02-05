-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);

-- Favorites table
CREATE TABLE favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    site_id INT NOT NULL,
    site_name VARCHAR(255) NOT NULL,
    line_designation VARCHAR(50) NOT NULL,
    direction VARCHAR(255) NOT NULL,
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_favorites_unique UNIQUE (user_id, site_id, line_designation, direction)
);

-- Sites cache table
CREATE TABLE sites_cache (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    site_id INT NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    last_updated TIMESTAMP NOT NULL
);

-- Indexes for performance
CREATE INDEX idx_favorites_user_id ON favorites(user_id);
CREATE INDEX idx_sites_cache_name ON sites_cache(name);
