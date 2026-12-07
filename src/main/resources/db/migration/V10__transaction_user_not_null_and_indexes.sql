UPDATE "transaction" t
SET user_id = a.user_id
    FROM accounts a
WHERE t.account_id = a.id AND t.user_id IS NULL;

ALTER TABLE "transaction" ALTER COLUMN user_id SET NOT NULL;

CREATE INDEX idx_transaction_user_date ON "transaction" (user_id, transaction_date);
CREATE INDEX idx_transaction_account   ON "transaction" (account_id);
CREATE INDEX idx_transaction_category  ON "transaction" (category_id);
CREATE INDEX idx_accounts_user         ON accounts (user_id);