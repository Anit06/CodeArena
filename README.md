# CodeArena

CodeArena is a coding practice and contest platform with user authentication, problem management, controlled submission evaluation, contests, leaderboards, and administrative analytics. Its React/Vite frontend calls a layered Spring Boot REST API backed by the existing MySQL schema `code_arena`.

## Features and architecture

- JWT authentication with BCrypt password hashing and role-based authorization.
- Problem library with filtering, search, and ADMIN management.
- Owner-scoped submission history and a limited evaluation demonstration.
- Contest registration, problem association, and contest leaderboards.
- Global rankings, user dashboard, and ADMIN analytics.
- Custom DSA demonstrations for search, sorting, lookup, aggregation, queues, heaps, stacks, and sets.

```mermaid
flowchart LR
  Browser[React + Bootstrap + Axios] -->|REST / bearer token| API[Spring Boot controllers]
  API --> Services[Services and validation]
  Services --> Repos[Spring Data JPA repositories]
  Repos --> DB[(MySQL code_arena)]
  Services --> DSA[DSA helpers and evaluator interface]
  Security[Spring Security + JWT filter] --> API
```

```mermaid
erDiagram
  USER ||--o{ SUBMISSION : creates
  PROBLEM ||--o{ SUBMISSION : receives
  USER ||--o{ CONTEST_PARTICIPANT : registers
  CONTEST ||--o{ CONTEST_PARTICIPANT : includes
  CONTEST }o--o{ PROBLEM : contains
  CONTEST ||--o{ SUBMISSION : optionally_scopes
  PROBLEM ||--o{ PROBLEM_TAG : has
```

## Requirements

- Java 21 (installed: 21.0.11)
- Maven 3.9+ (installed: 3.9.16)
- Node.js 20.19+ or 22.12+ (installed: 24.15.0)
- npm (installed: 11.12.1; use `npm.cmd` in PowerShell if script execution blocks `npm`)
- MySQL Server 8 and an existing `code_arena` schema

React, Bootstrap 5, Axios, React Router DOM, and Vite are already installed in `frontend/`. No additional frontend install is needed unless `node_modules` is removed.

## Configure the database

Copy `backend/.env.example` to `backend/.env`, then set `DB_PASSWORD` to your local MySQL password. This file is ignored by Git. The application reads it when started with `backend` as its working directory. The schema must already exist; startup does not drop or recreate it. Hibernate `ddl-auto=update` creates or updates entity tables within that schema.

```powershell
Copy-Item backend/.env.example backend/.env
# Edit backend/.env and enter your local password.
```

`database/schema.sql` is a non-destructive setup note. It does not drop or recreate the existing schema. `CORS_ALLOWED_ORIGINS` is a comma-separated allowlist of exact frontend origins; set it to the deployed HTTPS origin(s) in deployment. Do not use `*` for authenticated browser access.

## Run the backend

```powershell
cd backend
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. `GET http://localhost:8080/api/health` returns API and database status.

## Authentication

Add a private Base64 encoded random key of at least 32 bytes as `JWT_SECRET` in `backend/.env`; set `JWT_EXPIRATION_MS` to the desired token lifetime (default 900000 milliseconds). Generate a key in PowerShell with:

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Authentication routes:

- `POST /api/auth/register` — accepts `username`, `email`, and `password`; validates fields, rejects duplicate usernames/emails, stores a BCrypt hash, assigns the `USER` role, and returns a bearer token.
- `POST /api/auth/login` — accepts `email` and `password`; returns a bearer token or a generic invalid-credentials response.
- `GET /api/auth/me` — requires `Authorization: Bearer <token>` and returns the authenticated user's public profile.

JWT validation uses the configured signature and expiration. Spring Security runs statelessly; `/api/health`, registration, and login are public, and the other API routes require a valid token. Roles are persisted as `USER`/`ADMIN` and exposed as Spring authorities for method-level authorization. Password hashes are excluded from response DTOs. The frontend keeps the token in memory and sends it with Axios; reloading the page clears the session, which avoids persistent browser storage of the bearer token.

## Run the frontend

In a second terminal from the repository root:

```powershell
cd frontend
npm.cmd run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). The status page calls the health endpoint through Axios. Set `VITE_API_BASE_URL` in `frontend/.env.local` if the backend uses another URL.

## Project layout

- `backend/src/main/java/com/codearena/config`: security, password encoder, and CORS configuration.
- `controller`, `service`, and `dto`: health REST endpoint, connectivity check, and response contract.
- `entity` and `repository`: initial JPA models and Spring Data repositories for users, problems, contests, submissions, and participants.
- `algorithms`, `strategy`, `exception`, and `security`: package locations for later implementation steps.
- `frontend/src/components`, `pages`, `services`, `context`, `assets`, and `styles`: frontend feature locations; the Axios client is in `services`.
- `database/schema.sql`: non-destructive database setup note.

Entities use unique user email/username, a unique problem slug, foreign keys for submissions and participation, and a unique contest/user pair to prevent duplicate participation. Hibernate is configured with `ddl-auto=update`; use a reviewed migration process for production schema evolution and take backups before deployment.

## Problem management

Problem reads are public. Create, update, and delete require a JWT whose account role is `ADMIN`. New registrations are always `USER`; promote a trusted account through MySQL Workbench when setting up an administrator:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

Problem endpoints:

| Method and path | Access | Purpose |
| --- | --- | --- |
| `GET /api/problems?page=0&size=10&difficulty=EASY&search=array` | Public | Paginated list; optional title search and difficulty filter |
| `GET /api/problems/{id}` | Public | Full problem details |
| `POST /api/problems` | ADMIN | Create a problem |
| `PUT /api/problems/{id}` | ADMIN | Replace problem fields |
| `DELETE /api/problems/{id}` | ADMIN | Delete a problem and its tags |

Create/update JSON fields are `title`, `description`, `difficulty` (`EASY`, `MEDIUM`, or `HARD`), `category`, `constraints`, `sampleInput`, `sampleOutput`, `expectedExplanation`, and a non-empty `tags` array. Successful creation returns `201`, deletion returns `204`; invalid fields return `400`, duplicate generated slugs return `409`, and missing IDs return `404`. The listing response contains `content`, `page`, `size`, `totalElements`, and `totalPages`.

The existing `problems` table is updated in place by Hibernate to add the requested text fields, category, and `updated_at`, while preserving its unique slug. Tags are stored in a `problem_tags` collection table with a unique `(problem_id, tag)` constraint. Difficulty and title indexes support filtering and search. No database or table is dropped or recreated.

The frontend problem library is at `/problems`; details are at `/problems/{id}`. Admins see management controls at `/admin/problems` and can create or edit through the form routes. The pages reuse the existing in-memory authentication context and Axios token interceptor.

### DSA demonstrations

- `ProblemSearch`: naive, case-insensitive substring matching over a supplied list. For `p` problems, average title length `l`, and query length `q`, worst-case time is `O(p × l × q)`; output uses `O(r)` space for `r` matches.
- `ProblemSorter`: stable merge sort by title or difficulty. Time is `O(n log n)` and auxiliary space is `O(n)`.
- `ProblemLookup`: builds a `HashMap` ID index in `O(n)` time and `O(n)` space; subsequent lookup is `O(1)` average time.
- `UniqueTagManager`: normalizes and de-duplicates through a `HashSet`. Expected time is `O(t)` and space is `O(u)` for `t` inputs and `u` unique tags.

The paginated API uses database criteria for search and filtering; these standalone algorithm classes remain separate and are covered by unit tests.

## Code submissions

All submission routes require a valid bearer token. A user can only retrieve submissions belonging to their own account; an unknown or another user's submission returns `404`.

| Method and path | Purpose |
| --- | --- |
| `POST /api/submissions` | Create, queue, and evaluate a Java submission |
| `GET /api/submissions/{id}` | Retrieve the owner's submission and result |
| `GET /api/submissions/{id}/result` | Retrieve the owner's evaluation result and test cases |
| `GET /api/submissions/my` | Get the authenticated user's history |
| `GET /api/submissions/problem/{problemId}` | Get the authenticated user's attempts for one problem |

Submit JSON is `{ "problemId": 1, "sourceCode": "...", "language": "JAVA" }`. Contest problem submissions may also include `contestId`; the backend checks registration and contest/problem association before persisting the contest link. The persisted statuses are `PENDING`, `ACCEPTED`, `WRONG_ANSWER`, `COMPILATION_ERROR`, `RUNTIME_ERROR`, and `TIME_LIMIT_EXCEEDED`.

**Evaluation safety and limits:** the current `JavaSubmissionEvaluator` does not compile or execute submitted source. It supports only the `two-sum` slug and accepts only a whitespace-normalized match to its built-in reference solution. It runs the trusted in-process reference implementation over three fixed cases and compares expected and actual outputs. Other source receives `WRONG_ANSWER` with an explanation and is not executed. The reported `executionTimeMs` measures this internal reference check, not user-code performance. This is a controlled demonstration, not arbitrary Java judging; real execution requires an isolated sandbox. The `Run evaluation` and `Submit solution` controls both create a persisted submission through this endpoint.

`SubmissionEvaluator` is the abstraction point for a future sandbox-backed implementation. `SubmissionService` owns persistence and orchestration; the controller does not contain evaluation logic.

### Submission DSA demonstrations

- `SubmissionQueue`: FIFO queue of pending IDs. Enqueue/dequeue are `O(1)` average; space is `O(n)`. Processing is synchronous in this MVP.
- `SubmissionTracker`: `HashMap` status index with `O(1)` average update/lookup and `O(n)` space. MySQL remains the durable source of status.
- `SolvedProblemTracker`: per-user `HashSet` prevents duplicate solved IDs; insertion/lookup are `O(1)` average and space is `O(u)` unique solved pairs. The set is a runtime index; submission rows remain durable.
- `SubmissionHistory`: per-user `Stack` capped at 100 IDs; push/peek are `O(1)`, a recent-history snapshot is `O(k)`, and storage is bounded to 100 IDs per active user.
- `SubmissionSorter`: custom stable merge sorts by date, execution time, and score. Each takes `O(n log n)` time and `O(n)` auxiliary space. User history is sorted with this class.

## Contest management

Contest listing, details, and participant information are public. Registration and `My Contests` require authentication. Contest creation, updates, deletion, and problem association require `ADMIN`. Registration is rejected after the deadline or once the contest starts. An existing user/contest registration returns `409`; the database unique constraint remains authoritative.

| Method and path | Access | Purpose |
| --- | --- | --- |
| `GET /api/contests?status=UPCOMING&search=weekly&sort=START_TIME` | Public | List and filter contests; status/search/sort are optional |
| `GET /api/contests/{id}` | Public | Contest details and associated problems |
| `GET /api/contests/{id}/participants` | Public | Participant details |
| `POST /api/contests/{id}/register` | Authenticated | Register the current user |
| `GET /api/contests/my` | Authenticated | List the current user's contests |
| `POST /api/contests` | ADMIN | Create a contest |
| `PUT /api/contests/{id}` | ADMIN | Update contest details |
| `DELETE /api/contests/{id}` | ADMIN | Delete a contest (blocked while submissions reference it) |
| `POST /api/contests/{id}/problems/{problemId}` | ADMIN | Associate a problem |
| `DELETE /api/contests/{id}/problems/{problemId}` | ADMIN | Remove a problem association |

Create/update JSON fields are `title`, `description`, `startTime`, `endTime`, and `registrationDeadline`, all date values in ISO-8601 UTC form. End time must follow start time, and the registration deadline cannot follow start time. Contest status in responses is calculated from current time. The existing `starts_at` and `ends_at` columns are retained; Hibernate updates the schema in place. `contest_problems` stores the many-to-many associations, while `uk_contest_participant` enforces unique `(contest_id, user_id)` registrations. No schema drop or recreation is required.

### Contest DSA demonstrations

- `ContestLookup`: HashMap build is `O(n)` time/space; lookup is `O(1)` average.
- `ContestRegistrationTracker`: HashMap of HashSets marks and checks user/contest pairs in `O(1)` average; space is `O(r)` for `r` marked pairs. It is an in-memory runtime aid; MySQL is authoritative.
- `ContestScheduler`: priority-queue insertion is `O(log n)` per contest, peek is `O(1)`, and poll is `O(log n)`; storage is `O(n)`. The service builds one-shot ordering from database results.
- `ContestRegistrationQueue`: FIFO enqueue/dequeue are `O(1)` average; space is `O(n)`. Processing is synchronous in this MVP.
- `ContestSorter`: stable merge sort by start time or title is `O(n log n)` time and `O(n)` auxiliary space.
- `ContestSearch`: manual case-insensitive substring search takes worst-case `O(c × t × q)`, for `c` contests, title length `t`, and query length `q`; result storage is `O(m)` for `m` matches.

Contest integration tests exercise API authorization, registration rules, listing/details, participant and personal contest queries, date validation, problem associations, and MySQL schema metadata.

## Leaderboards and performance

Global ranks include only users with at least one accepted submission. Each accepted row increments accepted submissions; solved problems are deduplicated by user and problem. Ranking is deterministic: solved problems descending, accepted submissions descending, username alphabetical (case-insensitive, then case-sensitive and user ID as final tie breakers). Ranks are sequential, so ties are ordered deterministically rather than sharing a rank.

Contest ranks include registered participants, including participants with no accepted submissions. Only `ACCEPTED` submissions explicitly linked to that contest and to one of its problems contribute; each contest problem contributes at most once to solved count. Accepted submission count still counts all accepted rows for those associated problems. The contest problem page carries the contest ID into the submission request, and the backend validates that the user is registered and the problem belongs to that contest.

| Method and path | Access | Purpose |
| --- | --- | --- |
| `GET /api/leaderboard/global?page=0&size=10&search=alice` | Public | Paginated global ranking and optional username search |
| `GET /api/leaderboard/global/top?limit=10` | Public | Top K global users |
| `GET /api/leaderboard/contests/{contestId}?page=0&size=10&search=alice` | Public | Paginated ranking of registered contest participants |
| `GET /api/leaderboard/me` | Authenticated | Current user's rank, accepted totals, unique solves, contest count, and five recent accepted submissions |
| `GET /api/leaderboard/users/{userId}` | ADMIN | User performance details |

Page defaults to `0`, size to `10` (maximum `100`), and top K limit to `10` (maximum `100`). Negative pages, zero/oversized sizes, invalid IDs, and overlong searches are rejected. Public leaderboard DTOs expose user ID and username only; performance responses do not expose account email or credentials.

### Leaderboard DSA demonstrations

- `LeaderboardScoreAggregator`: HashMap aggregation is expected `O(n)` time. Space is `O(u + p)` for `u` users and `p` unique user/problem pairs, because the unique-problem requirement needs a set per user.
- `LeaderboardHeap`: selects top K in `O(n log k)` time and `O(k)` heap space, then sorts only the retained K entries.
- `LeaderboardSorter`: stable merge sort uses `O(n log n)` time and `O(n)` auxiliary space.
- `LeaderboardSearch`: case-insensitive username substring search is worst-case `O(n × m)` for n usernames of length up to m; result space is `O(r)` for r matches.
- `UserRankLookup`: binary search is `O(log n)` time and `O(1)` space; its input must be ordered by user ID. The performance service prepares that ordering before looking up rank.

The API reads accepted submission facts and participant projections from MySQL and computes ranks per request; it does not store duplicate score rows. Hibernate adds a composite `(status, user_id, problem_id)` submission index for these reads without dropping tables or data. Global ranking currently aggregates all accepted-submission facts in memory to establish exact ranks before pagination; top K avoids sorting the complete user list.

## Analytics and dashboard

All `/api/admin/analytics` endpoints require the `ADMIN` role. Admin analytics use database counts and grouped projections for submission statuses, daily activity, difficulty totals, most attempted problems, active users, and contest participation. The daily submissions endpoint accepts `days` from `1` to `365` (default `30`) and returns zero-filled dates plus a rolling seven-day total. User activity reports usernames only; it excludes email, password hashes, and tokens.

| Method and path | Access | Purpose |
| --- | --- | --- |
| `GET /api/admin/analytics/overview` | ADMIN | User/problem/contest/submission totals and acceptance rate |
| `GET /api/admin/analytics/submissions?days=30` | ADMIN | Daily counts, rolling seven-day totals, status distribution |
| `GET /api/admin/analytics/problems` | ADMIN | Difficulty distribution and most attempted problems |
| `GET /api/admin/analytics/users` | ADMIN | Ten most active users with accepted totals |
| `GET /api/admin/analytics/contests` | ADMIN | Contest participant/submission counts and total registrations |
| `GET /api/dashboard/me` | Authenticated | Current user's totals, acceptance rate, solves, global rank, contest count, and recent activity |

`/admin/analytics` is the responsive admin dashboard. It shows summary cards, daily activity, difficulty and status charts, and problem/user/contest tables. Charts use inline SVG and Bootstrap; no chart dependency was added. `/dashboard` shows the signed-in user's own performance and recent submissions. Acceptance rate is accepted submissions divided by all submissions, displayed as a percentage rounded to two decimal places; a user with no submissions has a zero rate and no global rank.

### Analytics DSA demonstrations

- `StatisticsAggregator` combines grouped status totals in expected `O(g)` time and `O(s)` space for `g` status groups and `s` status keys; acceptance-rate calculation is `O(1)`.
- `FrequencyCounter` uses a HashMap with expected `O(1)` weighted increments/lookups and `O(k)` space for k distinct keys. `StatisticsAggregator` uses it to normalize status counts.
- `ActivityWindowCalculator` fills missing dates and calculates trailing seven-day totals with a sliding window in `O(d)` time and `O(7 + d)` space including d returned points.
- `StatisticsSorter` is a stable merge sort with `O(n log n)` time and `O(n)` auxiliary space. It gives deterministic tie ordering to returned top problem/user lists.

Daily analytics use UTC dates. Aggregate endpoints query MySQL rather than loading entities, and recent user activity uses a bounded projection query. The dashboard reports the ten latest contests by start time. Overview counts cover the full existing database; no statistics tables or cached score records are created.

## Verify authentication

With MySQL running and `backend/.env` configured, run `mvn test` from `backend/`. The tests cover authentication, problem and contest management, submissions, leaderboard ranking, analytics aggregation, admin authorization, and user dashboard privacy. Integration tests use unique temporary rows and remove them afterward. Run `npm.cmd run build` from `frontend/` to verify the production bundle.

## Screenshots

No screenshots are currently checked into the repository. Add reviewed captures of the problem library, contest page, user dashboard, and admin analytics here when available. Do not include real user data or tokens in screenshots.

## Known limitations and deployment notes

- **Submission evaluation is not a Java execution service.** Submitted source is not compiled or executed. The current evaluator recognizes a whitespace-normalized reference solution for one supported problem and runs only trusted built-in logic. General online judging requires a separately isolated sandbox with resource limits and threat controls.
- Contest and submission history endpoints currently return complete matching result sets in some paths; large deployments need bounded pagination and query/index review.
- Exact global ranks are aggregated from accepted submission facts in memory per request. High-volume deployments should move ranking aggregation to scalable database queries or a maintained cache with invalidation.
- Runtime DSA trackers and synchronous queues are demonstration helpers, not durable or distributed job-processing infrastructure. Per-user tracker maps retain state for the process lifetime and do not evict inactive users, so they need lifecycle/size controls or replacement before a long-lived high-traffic deployment.
- CORS defaults to the local Vite origin and must be explicitly configured for deployment. Database TLS is not enabled by the local default JDBC URL; production database connectivity must use a private network and TLS-capable configuration.
- Authentication has no rate limiting, account lockout, or abuse monitoring. Add those controls before exposing registration/login to the public internet.
- The current tests and production build validate application behavior and bundling; they do not replace browser-level cross-origin checks, load tests, dependency scanning, or deployment security review.

CodeArena is a development project and is **not production-ready** until the evaluation sandbox, deployment database TLS, authentication abuse controls, bounded high-volume reads, and operational monitoring are addressed.
