package online_store_web.exceptions.order;

import online_store_web.exceptions.OnlineStoreWebException;

public class OrderCreatingException extends OnlineStoreWebException {
    public OrderCreatingException(String message) {
        super(message);
    }

    public OrderCreatingException(String message, Throwable cause) {
        super(message, cause);
    }
}
