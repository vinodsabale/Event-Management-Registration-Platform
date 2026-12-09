-- Local setup only: promote an already registered and email-verified account.
-- Replace the email with the intended platform administrator account.
UPDATE organizations
SET role = 'PLATFORM_ADMIN'
WHERE email = 'admin@example.com';
