package online_store_web.db.dao;

public interface UserDao {
    Long findIdByEmail(String email);
}
