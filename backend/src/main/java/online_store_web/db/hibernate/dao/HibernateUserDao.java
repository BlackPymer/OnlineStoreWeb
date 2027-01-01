package online_store_web.db.hibernate.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.UserDao;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.db.hibernate.HibernateUtil;
import online_store_web.db.entities.UserEntity;

import java.util.List;

public class HibernateUserDao implements UserDao {
    @Override
    public Long findIdByEmail(String email) {
        try (EntityManager em = HibernateUtil.open()) {
            List<Long> ids = em.createQuery(
                            "select u.id from UserEntity u where lower(u.email) = lower(:email)", Long.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultList();
            return ids.isEmpty() ? null : ids.get(0);
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try (EntityManager em = HibernateUtil.open()) {
            return !em.createQuery(
                            "select u from UserEntity u where lower(u.email) = lower(:email)", UserEntity.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultList().isEmpty();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public UserEntity findByEmail(String email) {
        try (EntityManager em = HibernateUtil.open()) {
            List<UserEntity> users = em.createQuery(
                            "select u from UserEntity u where lower(u.email) = lower(:email)", UserEntity.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public void save(UserEntity user) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            try {
                em.persist(user);
                em.getTransaction().commit();
            } catch (PersistenceException e) {
                em.getTransaction().rollback();
                throw e;
            }
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
