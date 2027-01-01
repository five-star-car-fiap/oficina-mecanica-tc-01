-- Migration: V20270101120000__add_password_to_user.sql
-- Created at: 2027-01-01T12:00:00-03:00
ALTER TABLE `user` ADD COLUMN password VARCHAR(255);
