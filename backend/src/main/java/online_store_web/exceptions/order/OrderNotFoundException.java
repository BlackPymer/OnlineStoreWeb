package online_store_web.exceptions.order;

import online_store_web.exceptions.OnlineStoreWebException;

public class OrderNotFoundException extends OnlineStoreWebException {
    public OrderNotFoundException(String message) {
        super(message);
    }
}
