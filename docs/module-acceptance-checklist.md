# Modules 1–11 acceptance checklist

Use this checklist on a clean local database and browser session. Mark PASS only after executing the test.

- [ ] M1: Register organization with logo; duplicate email rejected; verify email; login; refresh token; logout revokes session; forgot/reset password; profile update.
- [ ] M2: Dashboard metrics and event/registration lists show only the signed-in organization's data. Verify with two organizations.
- [ ] M3: Create/edit event with valid dates, event mode, venue, organizer details, banner and logo.
- [ ] M4: Edit page title/subtitle/highlights, add/remove/reorder/hide sections, set colors, preview before publish.
- [ ] M5: Add/remove fields, test required values, email validation and dropdown/radio/checkbox options on public form.
- [ ] M6: Configure multiple free ticket types, per-ticket quantity, event capacity and registration dates; test sold-out and closed windows.
- [ ] M7: Draft is not publicly visible; publish creates a readable public URL; unpublish/close/cancel stop public registration.
- [ ] M8: Register as a visitor without login; confirm unique ID, saved answers, ticket category, confirmation screen and email.
- [ ] M9: Check event totals, ticket breakdown, seats remaining, participant search, category/date filters, full details and CSV export.
- [ ] M10: Promote a separate account to PLATFORM_ADMIN; verify platform totals, organization activation/deactivation and event takedown; verify organizer receives 403 on admin APIs.
- [ ] M11: Test desktop/tablet/mobile, keyboard navigation, field errors, loading states, empty states and screen-reader labels.

## Important integration checks

- [ ] Organization A cannot GET/PUT/DELETE Organization B's event or participants (expect 404).
- [ ] Anonymous user can GET a published event and submit a registration, but cannot read organizer endpoints.
- [ ] Registration cannot exceed overall event capacity or a ticket category's quantity.
- [ ] Concurrent registrations at the last seat do not oversell (requires database locking/atomic capacity reservation before production).
- [ ] Admin role is enforced on the server, not only hidden in the UI.

## Engineering verification notes (2026-12-09)

- [x] Source tree contains backend and frontend implementation for modules 1–11.
- [x] React/JSX source syntax parsed successfully with the TypeScript JSX parser.
- [x] Public registration now obtains a pessimistic write lock on the event row before checking capacity, serializing concurrent registrations for the same event on databases that support row-level locking.
- [x] Per-ticket capacity uses a database count query instead of loading every registration into application memory.
- [x] Public registration rejects missing participant name and invalid/missing email before persistence.
- [ ] Maven compile and JUnit suite: not run in this environment (Maven executable/dependency cache unavailable).
- [ ] Vite production build: not run; `npm ci` timed out in this environment.
- [ ] MySQL integration tests, concurrent registration test, multi-organization isolation test, admin authorization test and full browser E2E: not run.

Do not treat source presence or static parsing as proof of runtime correctness. Complete every unchecked item on the target development machine before submission or production use.
