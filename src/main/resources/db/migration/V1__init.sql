create table habit (
  id         uuid         primary key,          -- UUIDv7, set by the app (Hibernate)
  name       varchar(40)  not null,
  emoji      varchar(16)  not null,
  created_at timestamptz  not null default now()
);

-- One row per day a habit was done. The primary key makes "done twice on one day"
-- impossible; the cascade removes a habit's history when the habit is deleted.
create table habit_completion (
  habit_id uuid   not null references habit(id) on delete cascade,
  day      date   not null,
  primary key (habit_id, day)
);
