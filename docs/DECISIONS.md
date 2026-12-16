# Expense Splitter: Design decisions
## 2026-12-15: Members are added by email
Display names are free labels and are not unique, so they can't identify someone when adding them to a group. Email is already unique and is the login identifier, so I use it for lookups. Alternative considered: a separate unique username, rejected because two name fields doing similar jobs adds confusion. Trade-off: a 404 on an unregistered email reveals which emails have accounts. Accepted for v1 of portfolio project. Emails are never returned in API responses; people are identified by user ID and display name.

## 2026-12-15: Emails stored and matched in lower case
Bob@x.com and bob@x.com are the same user. Lowercasing on the way in keeps everything consistent.

## 2026-12-15: Leaving a group deferred to v2
A "balance must be 0 to leave" rule can't be met in v1, because expenses can't be edited or deleted and payments can't be recorded. Shipping it would trap members in groups. Revisit once payment recording exists. As a result, balances always cover every current member, with no special cases.

## 2026-12-15: Status codes
Validation and business-rule failures return 400, auth failures 401, not-allowed 403, missing resources 404, conflicts 409. A small set used consistently.

## 2026-12-15: Balances are derived instead of stored
Computed from stored expense shares on request, so they can't drift out of sync with the expenses. The same applies to the settle-up plan.

## 2026-12-15: Remainders in equal splits
Leftover pence go one each to participants in ascending user ID order, so shares always sum exactly to the total (£1.00 among 3 = 34p, 33p, 33p). Rotating the extra penny fairly over time was rejected as extra complexity.

## 2026-12-15: Money as integer pence
Floating point can't represent decimal money exactly, so amounts are stored and calculated as integer pence. Single currency (GBP) in v1.

## 2026-12-16: Prefer alpine over trixie for psql docker image
Trying to save space on Mac, minor behavioural differences non-issue for portfolio project, prefer lower disk space.