# Database schema

```mermaid
erDiagram
  ORGANIZATIONS ||--o{ EVENTS : owns
  EVENTS ||--o{ REGISTRATIONS : receives
  ORGANIZATIONS ||--o{ REFRESH_TOKENS : has
  ORGANIZATIONS ||--o{ ACTION_TOKENS : has
  ORGANIZATIONS ||--o{ ACTIVE_ACCESS_TOKENS : has
  ORGANIZATIONS { bigint id PK varchar name varchar email UK varchar phone varchar password_hash varchar role boolean active boolean email_verified }
  EVENTS { bigint id PK bigint organization_id FK varchar name varchar category datetime starts_at datetime ends_at varchar venue varchar public_slug UK varchar status longtext landing_config longtext form_config longtext ticket_config int max_capacity }
  REGISTRATIONS { bigint id PK bigint event_id FK varchar registration_code UK varchar participant_name varchar participant_email varchar participant_phone varchar ticket_category_name varchar status datetime registered_at longtext participant_data_json }
```

The organization owns every event. Every organizer event/participant query resolves the owner from the authenticated principal and applies the organization ID on the server. Public visitors can only retrieve published events by slug and submit registrations. Admin APIs explicitly require `PLATFORM_ADMIN`.

Landing-page, form-field and ticket-category definitions are JSON stored on the event row; participant answers are JSON stored on each registration. This keeps custom forms extensible without creating a schema migration for every custom field. For high-volume production workloads, consider normalized child tables, immutable form versions and a transactional capacity-reservation table.

Local development uses Hibernate `ddl-auto: update`; use reviewed, versioned SQL migrations for production.
