package online_store_web.exceptions.db;

import online_store_web.exceptions.OnlineStoreWebException;

import java.sql.SQLException;

public class DataAccessException extends OnlineStoreWebException {
    public DataAccessException(String message, SQLException cause) {
        super(message, cause);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
