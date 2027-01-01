-- Migration: V20261229075931__create_table_service_order.sql
-- Created at: 2026-12-29T07:59:31-03:00

CREATE TABLE service_order
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id      BIGINT        NOT NULL,
    vehicle_id       BIGINT        NOT NULL,
    status           VARCHAR(40)   NOT NULL,
    reported_problem VARCHAR(1000) NOT NULL,
    diagnosis        VARCHAR(2000) NULL,
    created_at       DATETIME(6)   NOT NULL,

    CONSTRAINT fk_service_order_customer FOREIGN KEY (customer_id) REFERENCES `user` (id),
    CONSTRAINT fk_service_order_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (id)
);
