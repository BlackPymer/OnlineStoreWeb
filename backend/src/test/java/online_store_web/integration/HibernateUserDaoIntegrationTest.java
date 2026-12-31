package online_store_web.integration;

import online_store_web.db.entities.UserEntity;
import online_store_web.db.hibernate.dao.HibernateUserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HibernateUserDaoIntegrationTest {
    private final HibernateUserDao userDao = new HibernateUserDao();

    @BeforeEach
    void setUp() {
        TestDb.clear();
    }

    @Test
    void savePersistsUserAndFindMethodsReturnIt() {
        UserEntity user = new UserEntity("bob@example.com");
        user.setName("Боб");

        userDao.save(user);

        assertTrue(userDao.existsByEmail("bob@example.com"));
        UserEntity found = userDao.findByEmail("bob@example.com");
        assertNotNull(found);
        assertEquals("Боб", found.getName());
        assertEquals("bob@example.com", found.getEmail());
        assertEquals(found.getId(), userDao.findIdByEmail("bob@example.com"));
    }

    @Test
    void existsByEmailReturnsFalseForUnknownEmail() {
        assertFalse(userDao.existsByEmail("nobody@example.com"));
    }
}
