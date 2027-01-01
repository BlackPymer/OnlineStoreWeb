INSERT INTO orders (user_id, buyer_name, buyer_email, order_date, total)
VALUES ((SELECT id FROM users WHERE email = 'bob@example.com'),
        'Боб',
        'bob@example.com',
        '2026-12-01 10:00:00',
        120.00);

INSERT INTO order_items (order_id, product_id, product_name, price, quantity, line_total)
VALUES ((SELECT id FROM orders ORDER BY id LIMIT 1),
        (SELECT id FROM products WHERE name = 'Клавиатура'),
        'Клавиатура',
        60.00,
        2,
        120.00);
