package finance.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class LimitExceptionHandler {

    public static class LimitNotFoundException extends RuntimeException {
        public LimitNotFoundException(Long accountId) {
            super("Ліміт для рахунку з ID " + accountId + " не знайдено");
        }
    }

    public static class DailyLimitExceededException extends RuntimeException {
        public DailyLimitExceededException(Double limit) {
            super("Перевищено денний ліміт переказів: " + limit);
        }
    }

    @ExceptionHandler(LimitNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            LimitNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(404, ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(DailyLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleLimitExceeded(
            DailyLimitExceededException ex, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse(422, ex.getMessage(), request.getRequestURI()));
    }
}