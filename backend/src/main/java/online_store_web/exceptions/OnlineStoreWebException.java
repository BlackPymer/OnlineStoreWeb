package online_store_web.exceptions;

public class OnlineStoreWebException extends RuntimeException {
    public OnlineStoreWebException(String message) {
        super(message);
    }

    public OnlineStoreWebException(String message, Throwable cause) {
        super(message, cause);
    }
}
