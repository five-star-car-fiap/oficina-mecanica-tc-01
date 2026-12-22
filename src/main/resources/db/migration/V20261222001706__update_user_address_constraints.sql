-- Migration: V20261222001706__update_user_address_constraints.sql
-- Created at: 2026-12-22T00:17:06-03:00
ALTER TABLE `user` MODIFY COLUMN number VARCHAR(6);
ALTER TABLE `user` MODIFY COLUMN zip_code VARCHAR(8);
ALTER TABLE `user` MODIFY COLUMN neighborhood VARCHAR(100);
ALTER TABLE `user` MODIFY COLUMN state VARCHAR(2);