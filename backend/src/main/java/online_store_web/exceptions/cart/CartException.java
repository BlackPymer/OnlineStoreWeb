package online_store_web.exceptions.cart;

import online_store_web.exceptions.OnlineStoreWebException;

public class CartException extends OnlineStoreWebException {
    public CartException(String message) {
        super(message);
    }

    public CartException(String message, Throwable cause) {
        super(message, cause);
    }
}
