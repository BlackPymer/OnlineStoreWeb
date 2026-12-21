package online_store_web.db.hibernate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class HibernateUtil {
    private static final String USER = System.getenv("USER");

    private static final EntityManagerFactory EMF = build();

    private static EntityManagerFactory build() {
        Map<String, Object> overrides = new HashMap<>();
        overrides.put("jakarta.persistence.jdbc.user", USER);
        overrides.put("jakarta.persistence.jdbc.password", "30062008");
        return Persistence.createEntityManagerFactory("online_store_web", overrides);
    }

    public static EntityManager open() {
        return EMF.createEntityManager();
    }

    private HibernateUtil() {
    }
}