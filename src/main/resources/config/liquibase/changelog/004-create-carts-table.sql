--liquibase formatted sql

--changeset samson.kayode:004-create-carts-table
CREATE TABLE IF NOT EXISTS carts (
                    id      SERIAL PRIMARY KEY,
                    user_id      INT NOT NULL,
                    status       VARCHAR(20) DEFAULT 'OPEN', -- OPEN, CHECKED_OUT
                    created_on   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_on   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);