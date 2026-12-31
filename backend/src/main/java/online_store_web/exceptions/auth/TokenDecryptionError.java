package online_store_web.exceptions.auth;

import online_store_web.exceptions.OnlineStoreWebException;

public class TokenDecryptionError extends OnlineStoreWebException {
    public TokenDecryptionError(String message, Exception e) {
        super(message, e);
    }
}
