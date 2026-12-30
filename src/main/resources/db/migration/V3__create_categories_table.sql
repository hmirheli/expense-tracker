CREATE TABLE categories
(
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT       NOT NULL REFERENCES users (id),
    name    VARCHAR(100) NOT NULL,
    UNIQUE (user_id, name),
    UNIQUE (id, user_id)
);