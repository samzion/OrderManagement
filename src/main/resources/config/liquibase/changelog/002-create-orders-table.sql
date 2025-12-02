--liquibase formatted sql

--changeset samson.kayode:002-create-orders-table
CREATE TABLE IF NOT EXISTS orders (
                                       id BIGSERIAL PRIMARY KEY,
                                       user_id BIGINT NOT NULL,                      -- buyer (from UserManagement DB)
                                       status VARCHAR(20) DEFAULT 'PENDING',         -- PENDING, CONFIRMED, CANCELLED
                                       transaction_id BIGINT NULL,
                                       created_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                       updated_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                   );