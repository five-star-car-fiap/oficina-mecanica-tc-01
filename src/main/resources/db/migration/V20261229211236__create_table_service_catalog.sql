CREATE TABLE service_catalog
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255)   NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    created_at DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)    NULL     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_service_catalog_price_non_neg CHECK (unit_price >= 0)
);
