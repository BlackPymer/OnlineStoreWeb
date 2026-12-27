package online_store_web.exceptions.auth;

import online_store_web.exceptions.OnlineStoreWebException;

public class LoginException extends OnlineStoreWebException {
    public LoginException(String message) {
        super(message);
    }
}
