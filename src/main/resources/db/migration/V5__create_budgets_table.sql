CREATE TABLE budgets
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT     NOT NULL REFERENCES users (id),
    category_id BIGINT     NOT NULL,
    month       VARCHAR(7) NOT NULL CHECK (month ~ '^\d{4}-(0[1-9]|1[0-2])$'
) ,
    limit_amount    DECIMAL(12,2)  NOT NULL CHECK (limit_amount>0),
    UNIQUE (user_id,category_id,month),
    FOREIGN KEY (category_id,user_id) REFERENCES categories (id,user_id)
);