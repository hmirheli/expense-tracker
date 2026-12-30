CREATE TABLE expenses
(
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users (id),
    category_id     BIGINT         NOT NULL,
    amount          DECIMAL(12, 2) NOT NULL CHECK ( amount > 0 ),
    description     VARCHAR(255),
    spent_at        DATE           NOT NULL,
    idempotency_key VARCHAR(100)   NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL,
    UNIQUE (user_id, idempotency_key),
    FOREIGN KEY (category_id, user_id) REFERENCES categories (id, user_id)
);