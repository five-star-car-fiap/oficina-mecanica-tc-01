-- Migration: V20261221183710__create_table_stock_item.sql
-- Created at: 2026-12-21T18:37:10-03:00
CREATE TABLE stock_item
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku              VARCHAR(40)                         NOT NULL UNIQUE,
    name             VARCHAR(255)                        NOT NULL,
    item_type        ENUM ('PART', 'SUPPLY')             NOT NULL,
    measure_unit     ENUM ('KG', 'G', 'ML', 'L', 'UNIT') NOT NULL,
    total_balance    DECIMAL(12, 3)                      NOT NULL DEFAULT 0.000,
    reserved_balance DECIMAL(12, 3)                      NOT NULL DEFAULT 0.000,
    unit_price       DECIMAL(12, 2)                      NOT NULL DEFAULT 0.00,
    created_at       DATETIME(6)                         NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at       DATETIME(6)                         NULL     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_stock_item_total_non_neg CHECK (total_balance >= 0),
    CONSTRAINT chk_stock_item_reserved_non_neg CHECK (reserved_balance >= 0),
    CONSTRAINT chk_stock_item_reserved_lte_total CHECK (reserved_balance <= total_balance),
    CONSTRAINT chk_stock_item_price_non_neg CHECK (unit_price >= 0)
);