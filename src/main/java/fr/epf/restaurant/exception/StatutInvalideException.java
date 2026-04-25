package fr.epf.restaurant.exception;

public class StatutInvalideException extends RuntimeException {
    public StatutInvalideException() {
    }

    public StatutInvalideException(String message) {
        super(message);
    }

    public StatutInvalideException(Throwable cause) {
        super(cause);
    }

    public StatutInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}