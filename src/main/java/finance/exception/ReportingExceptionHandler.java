package finance.exception;

import finance.controller.ReportingController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ReportingController.class)
public class ReportingExceptionHandler {

    public static class ReportNotFoundException extends RuntimeException {
        public ReportNotFoundException(Long accountId) {
            super("Звіт для рахунку з ID " + accountId + " не знайдено");
        }
    }

    @ExceptionHandler(ReportNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ReportNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(404, ex.getMessage(), request.getRequestURI()));
    }
}