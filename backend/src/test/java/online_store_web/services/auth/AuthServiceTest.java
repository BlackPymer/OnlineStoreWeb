package online_store_web.services.auth;

import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.UserEntity;
import online_store_web.dto.auth.LoginRequest;
import online_store_web.dto.auth.LoginResponse;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.services.TokenWorker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.security.auth.login.LoginException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserDao userDao;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        authService = new AuthService(userDao);
    }

    @Test
    void loginExistingUserDoesNotSaveAndReturnsToken() throws Exception {
        UserEntity user = new UserEntity("bob@example.com");
        user.setName("Боб");
        when(userDao.existsByEmail("bob@example.com")).thenReturn(true);
        when(userDao.findByEmail("bob@example.com")).thenReturn(user);

        LoginResponse response = authService.login(new LoginRequest("bob@example.com"));

        assertEquals("bob@example.com", TokenWorker.decryptToken(response.token()));
        verify(userDao, never()).save(any());
    }

    @Test
    void loginNewUserSavesAndReturnsToken() throws Exception {
        UserEntity user = new UserEntity("alice@example.com");
        when(userDao.existsByEmail("alice@example.com")).thenReturn(false);
        when(userDao.findByEmail("alice@example.com")).thenReturn(user);

        LoginResponse response = authService.login(new LoginRequest("alice@example.com"));

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userDao).save(captor.capture());
        assertEquals("alice@example.com", captor.getValue().getEmail());
        assertEquals("Покупатель", captor.getValue().getName());
        assertEquals("alice@example.com", TokenWorker.decryptToken(response.token()));
    }

    @Test
    void loginNormalizesEmailCaseAndSpaces() throws Exception {
        UserEntity user = new UserEntity("bob@example.com");
        user.setName("Боб");
        when(userDao.existsByEmail("bob@example.com")).thenReturn(true);
        when(userDao.findByEmail("bob@example.com")).thenReturn(user);

        LoginResponse response = authService.login(new LoginRequest("  BOB@Example.com "));

        verify(userDao, never()).save(any());
        assertEquals("bob@example.com", TokenWorker.decryptToken(response.token()));
    }

    @Test
    void loginWrapsDataAccessException() {
        when(userDao.existsByEmail("bob@example.com"))
                .thenThrow(new DataAccessException("db down", new RuntimeException()));

        LoginException ex = assertThrows(LoginException.class,
                () -> authService.login(new LoginRequest("bob@example.com")));

        assertEquals("Login failed. Please try again later.", ex.getMessage());
    }

    @Test
    void loginWrapsSaveDataAccessException() {
        when(userDao.existsByEmail("alice@example.com")).thenReturn(false);
        doThrow(new DataAccessException("db down", new RuntimeException())).when(userDao).save(any());

        LoginException ex = assertThrows(LoginException.class,
                () -> authService.login(new LoginRequest("alice@example.com")));

        assertEquals("Login failed. Please try again later.", ex.getMessage());
    }
}
