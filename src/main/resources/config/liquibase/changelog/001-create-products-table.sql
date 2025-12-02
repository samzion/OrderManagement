--liquibase formatted sql

--changeset samson.kayode:001-create-products-table

 CREATE TABLE IF NOT EXISTS products (
                      id BIGSERIAL PRIMARY KEY,
                      merchant_id BIGINT NOT NULL,                  -- merchant ID from UserManagement DB
                      name VARCHAR(255) NOT NULL,
                      price DECIMAL(12,2) NOT NULL,
                      stock INT NOT NULL CHECK (stock >= 0),        -- available units
                      category VARCHAR(100),
                      created_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                      updated_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                  );