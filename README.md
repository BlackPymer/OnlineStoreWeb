# OnlineStoreWeb — «Клава и Мышь»

Учебный интернет-магазин компьютерной периферии: каталог, корзина в `HttpSession`,
оформление заказа со снимком цен/названий, админка товаров и заказов.
Backend: Java 21, Jakarta Servlet 6, JSP/JSTL, Hibernate 7, PostgreSQL; тесты — JUnit 5 + H2.

## Сборка и тесты

```bash
cd backend
mvn test          # юнит- и интеграционные тесты (H2 in-memory, БД не нужна)
mvn package       # WAR: backend/target/online_store_web-1.0-SNAPSHOT.war (для Tomcat 10.1+)
```

## База данных

PostgreSQL, БД `java_shop` на `localhost:5432`. Схема, сид и **точная команда пересоздания базы**
описаны в [`backend/src/main/java/online_store_web/db/sql/README.md`](backend/src/main/java/online_store_web/db/sql/README.md).

Пароль БД в исходниках не хранится. Перед запуском Tomcat задайте переменные окружения
(или системные свойства JVM `-Ddb.user=... -Ddb.password=...`):

- `DB_USER` — пользователь PostgreSQL (по умолчанию текущий пользователь ОС);
- `DB_PASSWORD` — пароль PostgreSQL.

## Контракт клиент↔сервер

`contract.txt` — актуальное описание страниц, форм, редиректов и сообщений (синхронизировано с JSP и сервлетами).
