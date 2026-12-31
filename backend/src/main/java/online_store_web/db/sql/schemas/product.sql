CREATE TABLE IF NOT EXISTS products
(
    id          BIGINT GENERATED ALWAYS AS identity primary key,
    name        text           not null unique Check (length(name) > 0 and length(name) < 101),
    price       NUMERIC(10, 2) not null CHECK (price > 0 and price <= 1000000),
    description text check (description is null or length(description) <= 1000),
    category_id BIGINT         not null references categories (id)
);