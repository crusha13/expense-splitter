# API Endpoint List

| Method | Path                     | Auth   | Story |
|:--------:|:--------------------------:|:--------:|:-------:|
| POST   | /auth/register           | public | US-1  |
| POST   | /auth/login              | public | US-2  |
| POST   | /groups                  | token  | US-3  |
| GET    | /groups                  | token  | US-3  |
| GET    | /groups/{id}             | member | US-8  |
| POST   | /groups/{id}/members     | member | US-4  |
| POST   | /groups/{id}/expenses    | member | US-5  |
| GET    | /groups/{id}/expenses    | member | US-8  |
| GET    | /groups/{id}/balances    | member | US-6  |
| GET    | /groups/{id}/settle-up   | member | US-7  |