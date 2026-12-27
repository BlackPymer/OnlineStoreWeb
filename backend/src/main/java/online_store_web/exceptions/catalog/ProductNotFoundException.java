package online_store_web.exceptions.catalog;

import online_store_web.exceptions.OnlineStoreWebException;

public class ProductNotFoundException extends OnlineStoreWebException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
