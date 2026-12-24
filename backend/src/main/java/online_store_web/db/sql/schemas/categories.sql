CREATE TABLE IF NOT EXISTS categories(
    id BIGINT GENERATED ALWAYS AS identity primary key,
    name text not null
)