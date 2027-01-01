CREATE TABLE IF NOT EXISTS orders
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT         NOT NULL REFERENCES users (id),
    buyer_name  TEXT           NOT NULL,
    buyer_email TEXT           NOT NULL,
    order_date  TIMESTAMP      NOT NULL,
    total       NUMERIC(10, 2) NOT NULL CHECK (total > 0)
);

CREATE TABLE IF NOT EXISTS order_items
(
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id     BIGINT         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id   BIGINT         NOT NULL,
    product_name TEXT           NOT NULL,
    price        NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    quantity     INT            NOT NULL CHECK (quantity > 0),
    line_total   NUMERIC(10, 2) NOT NULL CHECK (line_total > 0)
);
