# CodeArena Database Schema

## Database overview

The application connects to the existing MySQL 8 schema `code_arena`. This documentation was checked against both the Java entity mappings and the live schema using MySQL `INFORMATION_SCHEMA` and `SHOW CREATE TABLE` on 2026-12-21. No data or schema changes were made for this inspection.

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`; it does not drop tables. The JDBC URL and credentials are environment-driven (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`). `DB_NAME` defaults to `code_arena`; password has an empty default, so set it privately. Do not commit `.env` files.

### Column count

| Table | Columns |
| --- | ---: |
| `users` | 6 |
| `problems` | 12 |
| `problem_tags` | 2 |
| `contests` | 9 |
| `contest_problems` | 2 |
| `contest_participants` | 5 |
| `submissions` | 11 |
| **Total** | **47** |

`NULL (implicit)` below means MySQL allows NULL and reports `COLUMN_DEFAULT` as `NULL`; the DDL does not declare an explicit `DEFAULT NULL`. `—` means no declared default. Application-side field initializers and JPA lifecycle callbacks are described separately and are not database defaults.

## Table columns

### `users` — `User`

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `bigint` | No | Yes | — | Yes (PK) | — | Identity-generated user identifier. |
| `username` | `varchar(80)` | No | — | — | Yes (`uk_users_username`) | — | Public username. |
| `email` | `varchar(254)` | No | — | — | Yes (`uk_users_email`) | — | Account email. |
| `password_hash` | `varchar(100)` | No | — | — | No | — | BCrypt password hash; never return it from API DTOs. |
| `role` | `enum('ADMIN','USER')` | No | — | — | No | — | Role enum stored by MySQL. JPA maps `UserRole` with `EnumType.STRING`, but the entity column declaration does not specify SQL `ENUM`. |
| `created_at` | `datetime(6)` | No | — | — | No | — | Account creation time; initialized by the Java entity. |

### `problems` — `Problem`

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `bigint` | No | Yes | — | Yes (PK) | — | Identity-generated problem identifier. |
| `title` | `varchar(160)` | No | — | — | No | — | Problem title. |
| `slug` | `varchar(180)` | No | — | — | Yes (`uk_problems_slug`) | — | Unique URL-friendly problem identifier. |
| `difficulty` | `varchar(10)` | No | — | — | No | — | Difficulty string (application values include EASY, MEDIUM, HARD). |
| `category` | `varchar(100)` | No | — | — | No | — | Problem category. |
| `description` | `text` | No | — | — | No | — | Full problem description. |
| `constraints` | `text` | No | — | — | No | — | Problem constraints. |
| `sample_input` | `text` | No | — | — | No | — | Sample input text. |
| `sample_output` | `text` | No | — | — | No | — | Sample output text. |
| `expected_explanation` | `text` | No | — | — | No | — | Explanation of expected output/solution. |
| `created_at` | `datetime(6)` | No | — | — | No | — | Creation timestamp; populated by `@PrePersist`. |
| `updated_at` | `datetime(6)` | No | — | — | No | — | Update timestamp; populated by `@PrePersist` and `@PreUpdate`. |

### `problem_tags` — `Problem.tags` element collection

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `problem_id` | `bigint` | No | Yes (composite) | `problems.id` | Yes as part of PK | — | Owning problem. |
| `tag` | `varchar(40)` | No | Yes (composite) | — | Yes as part of PK | — | Tag value; unique per problem. |

The composite primary key is (`problem_id`, `tag`). It enforces the same per-problem duplicate prevention intended by the JPA `uk_problem_tag` unique constraint, though the live database represents it as a primary key rather than a separately named unique key.

### `contests` — `Contest`

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `bigint` | No | Yes | — | Yes (PK) | — | Identity-generated contest identifier. |
| `title` | `varchar(160)` | No | — | — | No | — | Contest title. |
| `description` | `text` | Yes | — | — | No | `NULL (implicit)` | Contest description. |
| `starts_at` | `datetime(6)` | No | — | — | No | — | Contest start instant. |
| `ends_at` | `datetime(6)` | No | — | — | No | — | Contest end instant. |
| `registration_deadline` | `datetime(6)` | Yes | — | — | No | `NULL (implicit)` | Last registration time. |
| `status` | `varchar(20)` | No | — | — | No | — | Persisted contest status string. Entity initializes new instances to `UPCOMING`; no SQL default exists. |
| `created_at` | `datetime(6)` | No | — | — | No | — | Created timestamp; set by `@PrePersist`. |
| `updated_at` | `datetime(6)` | Yes | — | — | No | `NULL (implicit)` | Updated timestamp; set by `@PrePersist` / `@PreUpdate` for entity writes. |

### `contest_problems` — `Contest.problems` many-to-many join table

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `contest_id` | `bigint` | No | Yes (composite) | `contests.id` | Yes as part of PK | — | Contest endpoint of association. |
| `problem_id` | `bigint` | No | Yes (composite) | `problems.id` | Yes as part of PK | — | Problem endpoint of association. |

The composite primary key (`contest_id`, `problem_id`) prevents duplicate associations. A secondary index exists on `problem_id` for reverse lookups.

### `contest_participants` — `ContestParticipant`

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `bigint` | No | Yes | — | Yes (PK) | — | Identity-generated registration identifier. |
| `contest_id` | `bigint` | No | — | `contests.id` | Yes as pair (`uk_contest_participant`) | — | Registered contest. |
| `user_id` | `bigint` | No | — | `users.id` | Yes as pair (`uk_contest_participant`) | — | Registered user. |
| `score` | `int` | No | — | — | No | — | Participant score; Java initializes new entities to zero. |
| `joined_at` | `datetime(6)` | No | — | — | No | — | Registration timestamp; Java initializes it with `Instant.now()`. |

Unique constraint order is (`contest_id`, `user_id`), preventing duplicate registrations for the same user and contest. MySQL also has a secondary index on `user_id`.

### `submissions` — `Submission`

| Column Name | MySQL Data Type | Nullable | Primary Key | Foreign Key | Unique | Default Value | Description |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `bigint` | No | Yes | — | Yes (PK) | — | Identity-generated submission identifier. |
| `user_id` | `bigint` | No | — | `users.id` | No | — | Submission owner. |
| `problem_id` | `bigint` | No | — | `problems.id` | No | — | Target problem. |
| `contest_id` | `bigint` | Yes | — | `contests.id` | No | `NULL (implicit)` | Optional contest context. |
| `source_code` | `mediumtext` | Yes | — | — | No | `NULL (implicit)` | Submitted source text. |
| `status` | `varchar(30)` | No | — | — | No | — | Persisted status string, including PENDING and evaluation outcomes. Entity initializes it to PENDING. |
| `language` | `varchar(40)` | No | — | — | No | — | Submitted language identifier. |
| `execution_time_ms` | `bigint` | Yes | — | — | No | `NULL (implicit)` | Recorded evaluator duration in milliseconds. |
| `score` | `int` | Yes | — | — | No | `NULL (implicit)` | Optional score. |
| `evaluation_details` | `text` | Yes | — | — | No | `NULL (implicit)` | Evaluator result details. |
| `submitted_at` | `datetime(6)` | No | — | — | No | — | Submission timestamp; initialized in Java. |

## Relationships

| Parent | Child / association | Cardinality | Foreign key |
| --- | --- | --- | --- |
| `users` | `submissions` | One user to many submissions | `submissions.user_id → users.id` |
| `problems` | `submissions` | One problem to many submissions | `submissions.problem_id → problems.id` |
| `contests` | `submissions` | One contest to zero or many submissions; submission contest is optional | `submissions.contest_id → contests.id` |
| `users` | `contest_participants` | One user to many registrations | `contest_participants.user_id → users.id` |
| `contests` | `contest_participants` | One contest to many registrations | `contest_participants.contest_id → contests.id` |
| `problems` | `problem_tags` | One problem to many tags | `problem_tags.problem_id → problems.id` |
| `contests` ↔ `problems` | `contest_problems` | Many-to-many | `contest_id → contests.id`; `problem_id → problems.id` |

`contest_participants` and `contest_problems` are junction tables. `problem_tags` is an element-collection table keyed by problem and tag, not a separate entity in the current source.

## Keys, unique constraints, and indexes

### Primary and unique keys

- `users`: primary key `id`; unique `uk_users_email(email)` and `uk_users_username(username)`.
- `problems`: primary key `id`; unique `uk_problems_slug(slug)`.
- `problem_tags`: composite primary key (`problem_id`, `tag`).
- `contests`: primary key `id`.
- `contest_problems`: composite primary key (`contest_id`, `problem_id`).
- `contest_participants`: primary key `id`; unique `uk_contest_participant(contest_id, user_id)`.
- `submissions`: primary key `id`.

### Secondary indexes observed in MySQL

- `problems`: `idx_problems_difficulty(difficulty)`, `idx_problems_title(title)`.
- `contests`: `idx_contests_start(starts_at)`.
- `contest_problems`: index on `problem_id` (reverse direction; primary key starts with `contest_id`).
- `contest_participants`: index on `user_id` (unique key starts with `contest_id`).
- `submissions`: `idx_submission_user_date(user_id, submitted_at)`, `idx_submission_user_problem(user_id, problem_id)`, `idx_submission_status_user_problem(status, user_id, problem_id)`, plus foreign-key support indexes on `contest_id` and `problem_id`.
- `users`: unique indexes on email and username.

## Mapping differences and verification notes

1. **`users.role` type:** live MySQL is `enum('ADMIN','USER')`. The entity uses `@Enumerated(EnumType.STRING)` and `@Column(length=20)` without an explicit enum column definition, which describes string enum persistence but does not explicitly request MySQL's native `ENUM`. Treat this as a real-schema/entity DDL difference; do not change it without a deliberate migration plan.
2. **Other status/difficulty values:** `Submission.status` and `Contest.status` are mapped as Java `String`; `SubmissionStatus` and `ContestStatus` are application enums, not `@Enumerated` entity mappings. `Problem.difficulty` is also a Java `String`, even though request validation/business logic uses the EASY/MEDIUM/HARD values. Their live SQL types are `varchar`, as documented above.
3. **`problem_tags` uniqueness representation:** entity declares `uk_problem_tag(problem_id, tag)`, while the live table uses `PRIMARY KEY(problem_id, tag)`. Duplicate prevention is equivalent; constraint representation/name differs.
4. **`contest_problems` uniqueness representation:** entity declares `uk_contest_problem(contest_id, problem_id)`, while the live table uses `PRIMARY KEY(contest_id, problem_id)`. Duplicate prevention is equivalent; the database's primary key already provides it.
5. **Application defaults are not SQL defaults:** role, contest status, participant score, participant join time, and submission status/time are initialized in Java or lifecycle callbacks. The inspected DDL declares no corresponding SQL defaults.
6. The live schema reports temporal fields as `datetime(6)`. JPA maps these Java `Instant` fields; UTC interpretation is controlled by the JDBC connection configuration (`serverTimezone=UTC`).

## MySQL Workbench inspection SQL

These statements are read-only and show the complete DDL, including indexes and foreign keys:

```sql
USE code_arena;

SHOW CREATE TABLE users;
SHOW CREATE TABLE problems;
SHOW CREATE TABLE problem_tags;
SHOW CREATE TABLE contests;
SHOW CREATE TABLE contest_problems;
SHOW CREATE TABLE contest_participants;
SHOW CREATE TABLE submissions;
```

This query lists all columns and metadata for the seven tables:

```sql
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_KEY,
    EXTRA
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'code_arena'
  AND TABLE_NAME IN (
      'users',
      'problems',
      'problem_tags',
      'contests',
      'contest_problems',
      'contest_participants',
      'submissions'
  )
ORDER BY TABLE_NAME, ORDINAL_POSITION;
```

To inspect foreign keys and referenced columns:

```sql
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'code_arena'
  AND TABLE_NAME IN (
      'users',
      'problems',
      'problem_tags',
      'contests',
      'contest_problems',
      'contest_participants',
      'submissions'
  )
ORDER BY TABLE_NAME, CONSTRAINT_NAME, ORDINAL_POSITION;
```
