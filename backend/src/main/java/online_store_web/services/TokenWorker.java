package online_store_web.services;

import online_store_web.db.entities.UserEntity;
import online_store_web.exceptions.auth.TokenDecryptionError;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public final class TokenWorker {
    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;

    private static final SecretKey KEY = loadKey();

    private TokenWorker() {
    }

    private static SecretKey loadKey() {
        String keyBase64 = System.getenv("TOKEN_KEY");
        if (keyBase64 == null || keyBase64.isBlank()) {
            try (InputStream in = TokenWorker.class.getResourceAsStream("/token.key")) {
                if (in == null) {
                    throw new IllegalStateException("token.key not found in classpath");
                }
                keyBase64 = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            } catch (IOException e) {
                throw new IllegalStateException("Failed to read token.key", e);
            }
        }

        byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
        if (keyBytes.length != 32) {
            throw new IllegalStateException("Token key must be 32 bytes (AES-256)");
        }
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static String generateToken(UserEntity userEntity) {
        try {
            return encrypt(userEntity.getEmail());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to encrypt token", e);
        }
    }

    public static String decryptToken(String token) throws TokenDecryptionError {
        try {
            return decrypt(token);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new TokenDecryptionError("Failed to decrypt token", e);
        }
    }

    private static String encrypt(String plain) throws GeneralSecurityException {
        byte[] iv = new byte[IV_LEN];
        new SecureRandom().nextBytes(iv);

        Cipher c = Cipher.getInstance(ALGO);
        c.init(Cipher.ENCRYPT_MODE, TokenWorker.KEY, new GCMParameterSpec(TAG_BITS, iv));
        byte[] ct = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));

        byte[] out = new byte[IV_LEN + ct.length];
        System.arraycopy(iv, 0, out, 0, IV_LEN);
        System.arraycopy(ct, 0, out, IV_LEN, ct.length);
        return Base64.getEncoder().encodeToString(out);
    }

    private static String decrypt(String encoded) throws GeneralSecurityException {
        byte[] all = Base64.getDecoder().decode(encoded);
        byte[] iv = Arrays.copyOfRange(all, 0, IV_LEN);
        byte[] ct = Arrays.copyOfRange(all, IV_LEN, all.length);

        Cipher c = Cipher.getInstance(ALGO);
        c.init(Cipher.DECRYPT_MODE, TokenWorker.KEY, new GCMParameterSpec(TAG_BITS, iv));
        return new String(c.doFinal(ct), StandardCharsets.UTF_8);
    }
}
