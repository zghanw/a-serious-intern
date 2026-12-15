-- ponytail: no index on updated_at; a table scan is fine at notes-app size. Add one past ~10k rows.
create table notes (
    id         bigint generated always as identity primary key,
    title      varchar(120) not null,
    content    text         not null,
    created_at timestamptz  not null,
    updated_at timestamptz  not null
);
