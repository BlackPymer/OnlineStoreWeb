CREATE TABLE IF NOT EXISTS users(
    id bigint generated always as identity primary key,
    email text not null unique,
    role text not null
);