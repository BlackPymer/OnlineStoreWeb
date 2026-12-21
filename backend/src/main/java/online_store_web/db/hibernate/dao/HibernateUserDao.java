package online_store_web.db.hibernate.dao;

import jakarta.persistence.EntityManager;
import online_store_web.db.dao.UserDao;
import online_store_web.db.hibernate.HibernateUtil;
import online_store_web.db.entities.UserEntity;

public class HibernateUserDao implements UserDao {
    @Override
    public Long findIdByEmail(String email) {
        return 0L;
    }

    @Override
    public boolean existsByEmail(String email) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("select u from UserEntity u where u.email = :email", UserEntity.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultList().size() == 1;
        }

    }

    @Override
    public UserEntity findByEmail(String email) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("select u from UserEntity u where u.email = :email", UserEntity.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultList().get(0);
        }
    }

    @Override
    public void save(UserEntity user) {

    }


}
