package online_store_web.exceptions.order;

import online_store_web.exceptions.OnlineStoreWebException;

public class OrderCreatingException extends OnlineStoreWebException {
    public OrderCreatingException(String message, Exception e) {
        super(message, e);
    }
}
