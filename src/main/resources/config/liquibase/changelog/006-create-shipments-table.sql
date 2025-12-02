--liquibase formatted sql

--changeset samson.kayode:006-create-shipments-table
CREATE TABLE IF NOT EXISTS shipments (
                    id BIGSERIAL PRIMARY KEY,
                    order_Item_id BIGINT NOT NULL REFERENCES order_items(id) ON DELETE CASCADE,
                    address VARCHAR(255) NOT NULL,
                    tracking_number VARCHAR(100),
                    status VARCHAR(20) DEFAULT 'PROCESSING',      -- PROCESSING, IN_TRANSIT, DELIVERED
                    shipped_on TIMESTAMP,
                    delivered_on TIMESTAMP
                );