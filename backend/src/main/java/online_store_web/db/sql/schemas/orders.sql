CREATE TABLE IF NOT EXISTS orders
(
    id         BIGINT generated always as identity primary key,
    product_id BIGINT         NOT NULL,
    user_id    BIGINT         NOT NULL,
    quantity   INT            NOT NULL CHECK ( quantity > 0 ),
    order_date DATE           NOT NULL,
    price      numeric(10, 2) NOT NULL check (price > 0),
    FOREIGN KEY (product_id) REFERENCES products (id),
    FOREIGN KEY (user_id) REFERENCES users (id)
)