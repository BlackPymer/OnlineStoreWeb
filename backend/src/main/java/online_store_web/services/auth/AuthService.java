package online_store_web.services.auth;

import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.UserEntity;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.db.hibernate.dao.HibernateUserDao;
import online_store_web.dto.auth.LoginRequest;
import online_store_web.dto.auth.LoginResponse;
import online_store_web.services.TokenWorker;

import javax.security.auth.login.LoginException;
import java.util.Locale;

public class AuthService {
    private static final String DEFAULT_BUYER_NAME = "Покупатель";

    private final UserDao userDao;

    public AuthService() {
        this(new HibernateUserDao());
    }

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public LoginResponse login(LoginRequest login) throws LoginException {
        String email = login == null || login.email() == null
                ? ""
                : login.email().trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty()) {
            throw new LoginException("Login failed. Please try again later.");
        }
        try {
            if (!userDao.existsByEmail(email)) {
                UserEntity created = new UserEntity(email);
                created.setName(DEFAULT_BUYER_NAME);
                userDao.save(created);
            }
            UserEntity user = userDao.findByEmail(email);
            if (user == null) {
                throw new LoginException("Login failed. Please try again later.");
            }
            return new LoginResponse(TokenWorker.generateToken(user));
        } catch (DataAccessException dae) {
            throw new LoginException("Login failed. Please try again later.");
        } catch (IllegalArgumentException e) {
            throw new LoginException("Generate token failed. Please try again later.");
        }
    }
}
