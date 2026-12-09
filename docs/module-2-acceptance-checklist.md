# Module 2 — Organization Dashboard Acceptance Checklist

This checklist maps directly to the assignment's Module 2 requirements.

| Requirement | Implementation | Verification |
|---|---|---|
| Total events created | `GET /api/v1/dashboard/summary` → `totalEvents` | Create event records for the signed-in organization and verify count |
| Total active events | `activeEvents` counts `PUBLISHED` events | Verify published events count; draft/closed/cancelled do not count |
| Total registrations | `totalRegistrations` counts `CONFIRMED` registrations belonging to this organization | Insert confirmed/cancelled registrations and verify only confirmed count |
| Upcoming events | Up to 5 events whose start is now or later, ascending | Verify dates and order |
| Past events | Up to 5 events whose start is before now, descending | Verify dates and order |
| Recent registrations | Up to 8 registrations, newest first | Verify participant and event details |
| Quick create action | Dashboard CTA navigates to `/events/new` | This route is a deliberate Module 3 hand-off placeholder; event creation itself is not part of Module 2 |
| Organization isolation | API derives organization from authenticated principal; all event/registration queries scope through `event.organization.id` | Sign in as two organizations and verify neither can see the other's data |
| Loading/error/empty UI | Dashboard handles loading, API failure and empty collections | Test new organization, stopped backend, and populated dashboard |
| Responsive UI | Responsive dashboard grid/table styles | Test desktop, tablet and mobile viewport widths |

## API contract

`GET /api/v1/dashboard/summary`

Authentication: `Authorization: Bearer <accessToken>`

The request does not accept an `organizationId`. The backend resolves the organization from the authenticated user's email to prevent clients from selecting another tenant.

## Metric definitions

- `totalEvents`: all event records owned by the organization.
- `activeEvents`: event records with status `PUBLISHED`.
- `totalRegistrations`: registrations with status `CONFIRMED` for events owned by the organization.
- Upcoming/past lists are date-based on `startsAt`; the active-event metric is status-based.

## Local test sequence

1. Sign in as a verified organization and open `/dashboard`.
2. Confirm the three metric cards and empty states render.
3. In a local development database only, edit `module-2-demo-data.sql` with the signed-in organization email and execute it once.
4. Refresh the dashboard and verify metrics, upcoming/past rows and recent registrations.
5. Sign in as a second organization and verify its dashboard does not show the first organization's records.
6. Call the dashboard endpoint without a bearer token and expect HTTP 401.
7. Call the dashboard endpoint with a valid token and expect HTTP 200.

Do not run demo SQL against production data. The demo SQL is sample data, not a production seed migration.
