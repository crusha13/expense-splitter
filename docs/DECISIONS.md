# Expense Splitter: Design decisions
## 2026-12-15: Members are added by email
Display names are free labels and are not unique, so they can't identify someone when adding them to a group.
Email is already unique and is the login identifier, so I use it for lookups.
Alternative considered: a separate unique username, rejected because two name fields doing similar jobs adds confusion.
Trade-off: a 404 on an unregistered email reveals which emails have accounts. Accepted for v1 of portfolio project.
Emails are never returned in API responses; people are identified by user ID and display name.

## 2026-12-15: Emails stored and matched in lower case
Bob@x.com and bob@x.com are the same user. Lowercasing on the way in keeps everything consistent.

## 2026-12-15: Leaving a group deferred to v2
A "balance must be 0 to leave" rule can't be met in v1,
because expenses can't be edited or deleted and payments can't be recorded. Shipping it would trap members in groups.
Revisit once payment recording exists. As a result, balances always cover every current member, with no special cases.

## 2026-12-15: Status codes
Validation and business-rule failures return 400, auth failures 401, not-allowed 403, missing resources 404,
conflicts 409. A small set used consistently.

## 2026-12-15: Balances are derived instead of stored
Computed from stored expense shares on request, so they can't drift out of sync with the expenses.
The same applies to the settle-up plan.

## 2026-12-15: Remainders in equal splits
Leftover pence go one each to participants in ascending user ID order, so shares always sum exactly to the total
(£1.00 among 3 = 34p, 33p, 33p). Rotating the extra penny fairly over time was rejected as extra complexity.

## 2026-12-15: Money as integer pence
Floating point can't represent decimal money exactly, so amounts are stored and calculated as integer pence.
Single currency (GBP) in v1.

## 2026-12-16: Prefer alpine over trixie for psql docker image
Trying to save space on Mac, minor behavioural differences non-issue for portfolio project, prefer lower disk space.

## 2026-12-18: Custom error format: not RFC 9457
All errors return `{status, message, fieldErrors?}` via record `ApiError` instead of Spring `ProblemDetail`.
AC and Section 7 define this shape and keeps project simpler. Handled this by overriding Spring
`handleExceptionInternal`. Can be revisited later.

## 2026-12-18: Single global handler
One `@RestControllerAdvice` `GlobalExceptionHandler` class extending `ResponseEntityExceptionHandler`.
Gives consistent JSON for our own responses and Spring defaults.

## 2026-12-18: Catch-all 500 internal error with generic message
Unhandled exceptions return `Internal server error` and trace is logged server-side only.
Satisfies "no stack trace in responses" and stops leaking of SQL and secrets via `ex.getMessage()`.
`application.yaml` contains `spring.web.include-stacktrace: never` as safety net.

## 2026-12-18: Fixed messages for Spring errors
Validation error returns fixed `Validation failed` because `ex.getMessage()` exposes internals.

## 2026-12-18: Exception types
Only `NotFoundException` (404) and `ConflictException` (409) exists as their own classes. 400 is mapped from Spring
exceptions. Create custom classes when we want to throw our own code on purpose.

## 2026-12-18: 401/403 deferred
401/403 errors out of scope for issue #3. Will revisit when Spring Security is configured. Create follow-up issue.

## 2026-12-18: Test approach
`@WebMvcTest` slice tests with throwaway endpoints and test-only `SecurityFilterChain` (CSRF off, permit all).
Tests the handler without real database or endpoints. Test config must not be deployed.

## 2026-12-18: Move API out of NFR and make its own section
Make API contract its own section 8 instead of a subsection of section 7 for clarity.

## 2026-12-19: Testcontainers over H2
Chose Testcontainers over H2 as it mimics a production PostgreSQL database in a production environment.

## 2026-12-19: Include column restrictions in JPA entity
Included column restrictions in JPA entities to make it clear what the restrictions are without looking at schema.