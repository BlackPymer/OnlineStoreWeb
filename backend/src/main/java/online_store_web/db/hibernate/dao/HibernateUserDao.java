package online_store_web.db.hibernate.dao;

import online_store_web.db.dao.UserDao;

public class HibernateUserDao implements UserDao {
    @Override
    public Long findIdByEmail(String email) {
        return 0L;
    }
}
