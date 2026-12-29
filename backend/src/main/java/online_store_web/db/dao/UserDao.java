package online_store_web.db.dao;

import online_store_web.db.entities.UserEntity;

public interface UserDao {
    Long findIdByEmail(String email);

    boolean existsByEmail(String email);

    UserEntity findByEmail(String email);

    void save(UserEntity user);

}
