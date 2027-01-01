CREATE TABLE IF NOT EXISTS users(
    id bigint generated always as identity primary key,
    name text not null check(length(name)>0 and length(name)<101),
    email text not null unique
);