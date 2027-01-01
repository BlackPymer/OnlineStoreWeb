# База данных `java_shop`: схема, сид, пересоздание

## Порядок загрузки

Файлы пронумерованы, поэтому их можно применять по алфавиту (или в указанном порядке):

**Схема (`schemas/`):**
1. `01_categories.sql` — таблица `categories`
2. `02_users.sql` — таблица `users`
3. `03_products.sql` — таблица `products` (FK на `categories`)
4. `04_orders.sql` — таблицы `orders` (FK на `users`) и `order_items` (FK на `orders`; `product_id` без FK — снимок заказа)

**Сид (`seeds/`, свежий старт 3/4/1/1/1):**
1. `01_users_seed1.sql` — покупатель Боб (`bob@example.com`)
2. `02_categories_seed1.sql` — Периферия, Мониторы, Аудио
3. `03_products_seed1.sql` — Клавиатура, Мышь, Коврик, Монитор 24
4. `04_orders_seed1.sql` — заказ Боба (Клавиатура × 2) — зависит от users/products

## Подключение приложения к PostgreSQL

Учётные данные в исходниках не хранятся. `HibernateUtil` берёт их из переменных окружения
(или системных свойств JVM):

- `DB_USER` (или `-Ddb.user`) — пользователь PostgreSQL; если не задан, берётся текущий пользователь ОС;
- `DB_PASSWORD` (или `-Ddb.password`) — пароль PostgreSQL.

В IntelliJ (Tomcat/SmartTomcat Run Configuration) добавьте в **Environment variables**, например:
`DB_USER=maksim;DB_PASSWORD=ваш_пароль`.
Для тестов (`mvn test`) ничего задавать не нужно — используется H2 in-memory.

## Точная команда пересоздания базы (сброс на свежий сид)

Из корня репозитория (PostgreSQL на `localhost:5432`, пользователь — текущий `$USER`):

```bash
cd backend/src/main/java/online_store_web/db/sql
export PGPASSWORD='ваш_пароль'   # пароль PostgreSQL (не хранится в репозитории)
psql -U "$USER" -h localhost -d postgres -v ON_ERROR_STOP=1 \
  -c "DROP DATABASE IF EXISTS java_shop;" \
  -c "CREATE DATABASE java_shop;"
psql -U "$USER" -h localhost -d java_shop -v ON_ERROR_STOP=1 \
  -f schemas/01_categories.sql \
  -f schemas/02_users.sql \
  -f schemas/03_products.sql \
  -f schemas/04_orders.sql \
  -f seeds/01_users_seed1.sql \
  -f seeds/02_categories_seed1.sql \
  -f seeds/03_products_seed1.sql \
  -f seeds/04_orders_seed1.sql
```

Проверка счётчиков после пересоздания (ожидается `3 / 4 / 1 / 1 / 1`):

```bash
psql -U "$USER" -h localhost -d java_shop -Atc \
  "SELECT (SELECT count(*) FROM categories), (SELECT count(*) FROM products), (SELECT count(*) FROM users), (SELECT count(*) FROM orders), (SELECT count(*) FROM order_items);"
```
