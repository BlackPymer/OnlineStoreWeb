package online_store_web.exceptions.order;

import online_store_web.exceptions.OnlineStoreWebException;

public class OrderLoadingException extends OnlineStoreWebException {
    public OrderLoadingException(String message, Throwable cause) {
        super(message, cause);
    }
}
