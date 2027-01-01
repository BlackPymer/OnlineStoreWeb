INSERT INTO products (name, price, description, category_id)
VALUES ('Клавиатура', 60.00, 'Проводная, тихие клавиши',
        (SELECT id FROM categories WHERE name = 'Периферия')),
       ('Мышь', 25.00, 'Оптическая, 3 кнопки',
        (SELECT id FROM categories WHERE name = 'Периферия')),
       ('Коврик', 15.00, 'Тканевый, 30×25 см',
        (SELECT id FROM categories WHERE name = 'Периферия')),
       ('Монитор 24', 300.00, 'IPS, Full HD',
        (SELECT id FROM categories WHERE name = 'Мониторы'));
