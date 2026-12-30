CREATE TABLE users (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    email          VARCHAR(255) NOT NULL UNIQUE CHECK ( email =lower(email)),
    password_hash  VARCHAR(100) NOT NULL ,
    created_at     TIMESTAMP NOT NULL DEFAULT now()
);