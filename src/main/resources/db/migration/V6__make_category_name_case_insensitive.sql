CREATE UNIQUE INDEX uq_categories_user_lower_name
    ON categories (user_id, lower(name));