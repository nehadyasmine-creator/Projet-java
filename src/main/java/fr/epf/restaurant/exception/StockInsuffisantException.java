package fr.epf.restaurant.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException() {
    }

    public StockInsuffisantException(String message) {
        super(message);
    }

    public StockInsuffisantException(Throwable cause) {
        super(cause);
    }

    public StockInsuffisantException(String message, Throwable cause) {
        super(message, cause);
    }
}
