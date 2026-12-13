create table habit (
  id         bigserial primary key,
  name       varchar(40)  not null,
  emoji      varchar(16)  not null,
  created_at timestamptz  not null default now()
);

-- One row per day a habit was done. The primary key makes "done twice on one day"
-- impossible; the cascade removes a habit's history when the habit is deleted.
create table habit_completion (
  habit_id bigint not null references habit(id) on delete cascade,
  day      date   not null,
  primary key (habit_id, day)
);
