package online_store_web.services;

import online_store_web.db.entities.UserEntity;
import online_store_web.exceptions.auth.TokenDecryptionError;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenWorkerTest {

    @Test
    void generatesAndDecryptsEmail() {
        UserEntity user = new UserEntity("alice@example.com");

        String token = TokenWorker.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("alice@example.com", TokenWorker.decryptToken(token));
    }

    @Test
    void generatesDifferentTokensForSameEmail() {
        UserEntity user = new UserEntity("alice@example.com");

        String first = TokenWorker.generateToken(user);
        String second = TokenWorker.generateToken(user);

        assertNotEquals(first, second);
    }

    @Test
    void decryptThrowsForGarbageToken() {
        assertThrows(TokenDecryptionError.class, () -> TokenWorker.decryptToken("not-a-token"));
    }

    @Test
    void decryptThrowsForTamperedToken() {
        String token = TokenWorker.generateToken(new UserEntity("alice@example.com"));
        String tampered = token.substring(0, token.length() - 2) + "AA";

        assertThrows(TokenDecryptionError.class, () -> TokenWorker.decryptToken(tampered));
    }
}
