-- Migration: V20270101163006__resize_user_password.sql
-- Created at: 2027-01-01T16:30:06-03:00
-- A BCrypt hash always has 60 characters.
ALTER TABLE `user` MODIFY COLUMN password VARCHAR(60);
