-- LOCAL DEVELOPMENT ONLY. Change the organization email before running.
-- This script creates sample dashboard data for one existing organization.
SET @organization_email = 'replace-with-your-verified-org-email@example.com';
SET @organization_id = (SELECT id FROM organizations WHERE LOWER(email) = LOWER(@organization_email) LIMIT 1);

-- Stop rather than silently inserting data for a missing account.
SELECT IF(@organization_id IS NULL,
  'ERROR: organization email was not found; update @organization_email first',
  CONCAT('Adding sample dashboard data for organization id ', @organization_id)) AS setup_status;

INSERT INTO events (organization_id, name, description, category, starts_at, ends_at, venue, event_mode, status, created_at, updated_at)
SELECT @organization_id, 'Product Community Meetup', 'Sample upcoming event for dashboard preview.', 'Community', DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY) + INTERVAL 3 HOUR, 'Pune', 'OFFLINE', 'PUBLISHED', NOW(), NOW()
WHERE @organization_id IS NOT NULL;

INSERT INTO events (organization_id, name, description, category, starts_at, ends_at, venue, event_mode, status, created_at, updated_at)
SELECT @organization_id, 'Developer Networking Evening', 'Sample past event for dashboard preview.', 'Networking', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 2 HOUR, 'Pune', 'OFFLINE', 'CLOSED', NOW(), NOW()
WHERE @organization_id IS NOT NULL;

SET @upcoming_event_id = (SELECT id FROM events WHERE organization_id = @organization_id AND name = 'Product Community Meetup' ORDER BY id DESC LIMIT 1);
SET @past_event_id = (SELECT id FROM events WHERE organization_id = @organization_id AND name = 'Developer Networking Evening' ORDER BY id DESC LIMIT 1);

INSERT INTO registrations (event_id, registration_code, participant_name, participant_email, participant_phone, ticket_category_name, status, participant_data_json, registered_at)
SELECT @upcoming_event_id, CONCAT('EVT-', UPPER(SUBSTRING(REPLACE(UUID(),'-',''),1,12))), 'Aarav Patil', 'aarav.demo@example.com', '+919876543210', 'General', 'CONFIRMED', JSON_OBJECT('source','module-2-demo'), NOW()
WHERE @upcoming_event_id IS NOT NULL;

INSERT INTO registrations (event_id, registration_code, participant_name, participant_email, participant_phone, ticket_category_name, status, participant_data_json, registered_at)
SELECT @past_event_id, CONCAT('EVT-', UPPER(SUBSTRING(REPLACE(UUID(),'-',''),1,12))), 'Anaya Deshmukh', 'anaya.demo@example.com', '+919876543211', 'Student Pass', 'CONFIRMED', JSON_OBJECT('source','module-2-demo'), DATE_SUB(NOW(), INTERVAL 19 DAY)
WHERE @past_event_id IS NOT NULL;
