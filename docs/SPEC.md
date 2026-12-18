# Expense Splitter: Specification

Status: **Approved for v1**
Last updated: 2026-12-15

## 1. Problem
People in a group lose track of who owes whom when sharing costs.

## 2. Goal
The app will let a user create or join a group, where expenses are logged.
The app will find who owes whom when sharing costs and the quickest way to settle debts.

## 3. Tech Stack
Java 25, Spring Boot, Gradle, Postgres, Spring Security, JPA, Flyway, JWT, React

## 4. Scope

### Must have
- Register
- Log in
- Group creation
- Add members to a group by email
- Add an expense (paid by me, amount, split equally among chosen members)
- View each member's balance
- Settle up
- View groups and expenses

### Won't have (for now)
- Different currencies
- Notifications
- Receipts or images of receipts
- Recurring expenses
- Mobile app
- Marking debts as settled/recording payments
- Mathematical minimum number of payments
- Limit of amount of groups a user can be in
- Editing or removing expenses
- Custom splits
- Leaving a group (needs payment recording first)
- Rotating remainders
- Removing other members
- Editing display name or email

## 5. Users and Permissions
For friends, couples, housemates. Users must have an account. Any user can create a group and invite people,
but only users inside a group can see that group and its expenses. Any user can create a group and add members.
Only group members can see group, group details and expenses. Members added by existing member using registered email.
No invitation email. Display names are not unique, just accessible labels. Users identified by user ID in API responses.

## 6. User Stories

### US-1: Register
As a user I want to create an account with my email, display name and password so I can use the app.

Acceptance criteria:
- Registering with a valid email, password and display name returns 201 and creates the user
- Registering with an email that already exists returns a 409
- Password shorter than 8 characters returns 400
- Password that doesn't contain at least one number, letter and symbol returns 400
- Registering with a display name that is too long returns 400
- Invalid email format returns 400
- Emails trimmed, stored and matched in lower case
- Display name longer than 50 chars returns 400
- Display names not unique
- Blank display name returns 400
- API never returns password or hash
- Emails lower case when sent
- Email longer than 255 chars returns 400

### US-2: Login
As a user I want to log in with my information so I can access my groups. 

Acceptance criteria:
- Logging in with correct credentials returns 200 and a JWT
- A request to protected endpoint with a valid token succeeds 
- Wrong password or unknown email returns a 401 with the same message for both
- Invalid token returns a 401
- Submitting blank fields returns a 400
- Email is matched case-insensitive

### US-3: Group creation
As a user I want to create a group so I can add people.

Acceptance criteria:
- Creating a group with valid name returns 201
- Creator shows in member list
- The new group appears in the group list (GET /groups)
- Group name is trimmed
- Empty group name returns 400
- Group name longer than 100 chars returns 400
- Creating group without valid token returns 401

### US-4: Add members to a group by email
As a group member I want to add members to my group so I can track expenses with them.

Acceptance criteria:
- Valid email returns a 201 and adds them to the member list
- Invalid email format returns a 400
- If email is already a member, return 409
- If email is not a user, return 404
- If I am not a member of the group, return 403
- No valid token returns 401
- Group doesn't exist return 404
- Adding myself returns 409
- Email is trimmed and matched case-insensitive
- Added user appears in member list, and group appears in their GET /groups
- Response contains user ID and display name, never email

### US-5: Add an expense
As a group member I want to add an expense I have paid so the balances update and the group can see.

Acceptance criteria:
- A valid expense returns 201 and appears in the group's expense list
- The payer is the requester
- Balances reflect the expense: the payer is credited the total and each participant is charged their share
- Title is trimmed; blank returns 400
- Title longer than 100 characters after trimming returns 400
- Amount missing or non-numeric returns 400
- Amount zero or negative returns 400
- Amount with more than 2 decimal places returns 400
- Amount greater than £10,000 returns 400
- Total is divided equally among participants in pence;
leftover pence go one each to participants in ascending user ID order
- Shares always sum exactly to the total (£1.00 among 3 = 34p, 33p, 33p)
- Zero participants returns 400
- A participant who is not a group member returns 400
- If the only participant is the payer, balances are unchanged
- Optional expense date defaults to today; a future date returns 400
- created_at is recorded automatically
- Requester is not a group member returns 403
- Group does not exist returns 404
- No valid token returns 401

### US-6: View balances
As a group member I want to view the balances of myself and my group members, so I know who is owed money and who owes it. 

Acceptance criteria:
- A member requesting balances returns 200
- Balance = total paid - total share, in pence 
- Positive means the member is owed money; negative means they owe money
- Every group member appears, even if zero balance
- Balances in a group sum to zero
- Group with no expenses returns 200 with all balances at 0 
- Group does not exist returns 404
- Balances are calculated from expense entries
- If I am not a member, return 403
- If my token is invalid, return 401
- Each entry contains user ID, display name and balance; no email

### US-7: Settle up
As a group member I want to view a suggested set of payments that settles the group's debts,
so everyone is square with as few payments as possible.

Acceptance criteria:
- A member requesting the plan with a valid token returns 200 with list of payments
- Each payment contains: payer (user ID and display name), receiver (user ID and display name) and amount in pence
- Every amount is greater than 0
- Applying all suggested payments makes group balance 0
- Plan contains at most group size - 1 payments
- If group is square, return 200 and empty list
- Same balances produce same plan (ties broken by lowest uID)
- Plan is calculated from balances and not stored
- If requester is not in the group return 403
- If the group does not exist return 404
- No valid token returns 401

### US-8: View groups and expenses
As a group member I want to view my group's details and expenses so I can see who is in the group and what's been spent.

Acceptance criteria:
- A member requesting a group returns 200 with group name and member list (user ID and display name)
- Member requesting expenses with valid token returns 200 and expenses list
- Expense contains: title, amount in pence, payer (user ID and display name), participants, date and created_at
- Expenses listed newest first by expense date, ties broken by created_at
- Group with no expenses returns 200 with empty list
- Emails never included in response
- Requester not group member return 403
- Group does not exist return 404
- No valid token return 401
- Group name is returned with member list

## 7. Non-functional requirements
### Data
- Money is stored and calculated as integer pence, never floats
- Single currency GBP
- Data persists in Postgres, schema managed by Flyway
- Balances and settle plans derived from stored expenses, not stored individually

### Security
- Passwords hashed with BCrypt and never returned by API
- Auth uses JWT; every endpoint except register and login requires valid token
- Only group members can change or view it
- Error responses do not include stack traces or Java details

### Quality
- Split and settle logic have unit tests
- Each endpoint has tests for success path and failure paths
- Project builds and tests CI on every push

## 8. API Contract
### Status codes
- 400 validation failure or broken rule (also malformed JSON)
- 401 missing, or invalid token, or wrong login credentials
- 403 logged in but not allowed (not a group member)
- 404 resource doesn't exist (group or user), or unknown URL
- 409 conflict with existing data (duplicate fields or already a member)
- 500 unexpected server error
- Emails are matched case-insensitive; display names not unique

### Error response format
All errors return JSON with this format:

| Field | Type | Notes |
|:---:|:---:|:---:|
|`status`|`int`|Same val as HTTP status code|
|`message`|`String`|Contains safe error description|
|`fieldErrors`|`List<FieldViolation>`|Optional list of fields violating the expected value|
|`FieldViolation`|`String name`, `String message`|Problem field and explanation of why|

### Example responses
#### Validation failure (400):
```json
{
  "status": 400,
  "message": "Validation failed",
  "fieldErrors": [
    { "field": "name", "message": "Name cannot be blank" }
  ]
}
```

#### Not found error (404):
```json
{
  "status": 404,
  "message": "Group not found",
}
```

### Error rules
- Responses never contain stack traces, class names or internals
- Unexpected errors return fixed messages; details only logged server-side
- `fieldErrors` is omitted entirely (not empty) when there are none
- Malformed JSON returns 400 without `fieldErrors` as there are no fields to identify

## 9. Definition of done
Works E2E, has tests, docs updated, green CI badge

## 10. Open Questions
### Resolved
- Should there be a limit on groups per user? *won't have*
- Should a non-member get 403 or 404 when requesting a group? *US-3*
- Is revealing that an email is unregistered acceptable? *US-4*
- Should I include a date field for when the expense was made? *US-5*
- Should I allow expenses that only one person in the group owes? *US-5*
- Expenses with remainders? *US-5*
- Can expenses be edited or deleted? *won't have*
- Custom splits *won't have*
- Leaving a group: cut from v1 *won't have* 
- Can anyone in the group add members or only the creator? *US-4*
- Are display names unique? *No, email is lookup key. US-1, US-4*