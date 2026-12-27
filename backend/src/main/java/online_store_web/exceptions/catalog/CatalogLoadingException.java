package online_store_web.exceptions.catalog;

import online_store_web.exceptions.OnlineStoreWebException;

public class CatalogLoadingException extends OnlineStoreWebException {
    public CatalogLoadingException(String message) {
        super(message);
    }
}
