-- Migration: V20261221200548__create_table_vehicle.sql
-- Created at: 2026-12-21T20:05:48-03:00
CREATE TABLE vehicle
(
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate              VARCHAR(7)   NOT NULL,
    model              VARCHAR(155) NOT NULL,
    color              VARCHAR(50)  NOT NULL,
    manufacturing_year INTEGER      NOT NULL,
    created_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)  NULL     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_manuf_year_bigger_than_zero CHECK (manufacturing_year >= 0),
    CONSTRAINT uk_vehicle_plate UNIQUE(plate)
);
