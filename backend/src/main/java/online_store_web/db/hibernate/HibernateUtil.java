package online_store_web.db.hibernate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class HibernateUtil {
    // Учётные данные БД не хранятся в исходниках: задаются переменными окружения
    // DB_USER / DB_PASSWORD (или системными свойствами db.user / db.password).
    // Если DB_USER не задан — используется текущий пользователь ОС.
    private static final String USER = user();
    private static final String PASSWORD = password();

    private static final EntityManagerFactory EMF = build();

    private static String user() {
        String value = System.getenv("DB_USER");
        if (value == null || value.isBlank()) value = System.getProperty("db.user");
        if (value == null || value.isBlank()) value = System.getProperty("user.name");
        return value;
    }

    private static String password() {
        String value = System.getenv("DB_PASSWORD");
        if (value == null) value = System.getProperty("db.password");
        return value == null ? "" : value;
    }

    private static EntityManagerFactory build() {
        Map<String, Object> overrides = new HashMap<>();
        overrides.put("jakarta.persistence.jdbc.user", USER);
        overrides.put("jakarta.persistence.jdbc.password", PASSWORD);
        return Persistence.createEntityManagerFactory("online_store_web", overrides);
    }

    public static EntityManager open() {
        return EMF.createEntityManager();
    }

    private HibernateUtil() {
    }
}
