-- Migration: V20261221183615__create_table_user.sql
-- Created at: 2026-12-21T18:36:15-03:00
CREATE TABLE user
(
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(255)        NOT NULL,
    cpf          VARCHAR(11) UNIQUE,
    cnpj         VARCHAR(14) UNIQUE,
    phone        VARCHAR(20) UNIQUE  NOT NULL,
    email        VARCHAR(255) UNIQUE NOT NULL,
    street       VARCHAR(255)        NOT NULL,
    number       VARCHAR(10),
    complement   VARCHAR(255),
    zip_code     VARCHAR(10),
    neighborhood VARCHAR(50),
    city         VARCHAR(100),
    state        VARCHAR(100),
    created_at   TIMESTAMP DEFAULT NOW(),
    updated_at   TIMESTAMP
);
