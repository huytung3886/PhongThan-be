ALTER TABLE accounts ADD COLUMN account VARCHAR(50);

UPDATE accounts
SET account = lower(regexp_replace(split_part(email, '@', 1), '[^a-zA-Z0-9._-]', '', 'g'))
WHERE account IS NULL;

UPDATE accounts
SET account = 'user' || id::text
WHERE account IS NULL
   OR account = ''
   OR account !~ '^[a-z0-9][a-z0-9._-]{2,49}$';

UPDATE accounts AS current
SET account = left(current.account, 40) || current.id::text
WHERE EXISTS (
    SELECT 1
    FROM accounts AS earlier
    WHERE earlier.account = current.account
      AND earlier.id < current.id
);

ALTER TABLE accounts ALTER COLUMN account SET NOT NULL;
ALTER TABLE accounts ADD CONSTRAINT accounts_account_unique UNIQUE (account);
