-- e-mails existentes em minúsculas
UPDATE users SET email = LOWER(TRIM(email));

-- unicidade sem diferenciar maiúsculas
CREATE UNIQUE INDEX idx_users_email_lower ON users (LOWER(email));

DROP INDEX IF EXISTS idx_category_name;
CREATE UNIQUE INDEX idx_category_name_lower ON category (LOWER(name));