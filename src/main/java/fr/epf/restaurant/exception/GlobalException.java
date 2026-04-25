package fr.epf.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("status", 404, "message", ex.getMessage()));
    }

    @ExceptionHandler(StockInsuffisantException.class)
    public ResponseEntity<Map<String, Object>> handleStockInsuffisant(StockInsuffisantException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
            .body(Map.of("status", 422, "message", ex.getMessage()));
    }

    @ExceptionHandler(StatutInvalideException.class)
    public ResponseEntity<Map<String, Object>> handleStatutInvalide(StatutInvalideException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST) // 400
            .body(Map.of("status", 400, "message", ex.getMessage()));
    }
}