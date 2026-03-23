package finance.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FraudExceptionHandler {

    public static class FraudDetectedException extends RuntimeException {
        public FraudDetectedException(Double amount) {
            super("Транзакцію на суму " + amount + " заблоковано як підозрілу");
        }
    }

    @ExceptionHandler(FraudDetectedException.class)
    public ResponseEntity<ErrorResponse> handleFraud(
            FraudDetectedException ex, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(403, ex.getMessage(), request.getRequestURI()));
    }
}