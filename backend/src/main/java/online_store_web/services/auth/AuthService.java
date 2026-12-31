package online_store_web.services.auth;

import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.UserEntity;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.db.hibernate.dao.HibernateUserDao;
import online_store_web.dto.auth.LoginRequest;
import online_store_web.dto.auth.LoginResponse;
import online_store_web.services.TokenWorker;

import javax.security.auth.login.LoginException;

public class AuthService {
    private final UserDao userDao;

    public AuthService() {
        this(new HibernateUserDao());
    }

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public LoginResponse login(LoginRequest login) throws LoginException {
        String email = login.email();
        try {
            if (!userDao.existsByEmail(email)) {
                userDao.save(new UserEntity(email));
            }
        } catch (DataAccessException dae) {
            throw new LoginException("Login failed. Please try again later.");
        }
        UserEntity user = userDao.findByEmail(email);
        try {
            return new LoginResponse(TokenWorker.generateToken(user));
        } catch (IllegalArgumentException e) {
            throw new LoginException("Generate token failed. Please try again later.");
        }
    }

}
