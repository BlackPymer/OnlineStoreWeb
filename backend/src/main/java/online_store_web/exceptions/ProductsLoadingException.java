package online_store_web.exceptions;

public class ProductsLoadingException extends OnlineStoreWebException {
    public ProductsLoadingException(String message, Exception e) {
        super(message, e);
    }
}
