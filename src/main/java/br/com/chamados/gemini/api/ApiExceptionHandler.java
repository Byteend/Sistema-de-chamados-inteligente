package br.com.chamados.gemini.api;

import br.com.chamados.gemini.service.GeminiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(GeminiException.class)
    public ResponseEntity<ApiError> handleGeminiException(
            GeminiException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(exception.getStatus())
                .body(new ApiError(exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String message = "Os dados enviados são inválidos.";
        if (exception.getBindingResult().getFieldError() != null) {
            message = exception.getBindingResult().getFieldError().getDefaultMessage();
        }
        return ResponseEntity.badRequest()
                .body(new ApiError(message, request.getRequestURI()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatusException(
            ResponseStatusException exception,
            HttpServletRequest request
    ) {
        String message = exception.getReason() == null
                ? "A solicitação não pôde ser concluída."
                : exception.getReason();
        return ResponseEntity.status(exception.getStatusCode())
                .body(new ApiError(message, request.getRequestURI()));
    }

    public static class ApiError {

        private final String error;
        private final String path;

        public ApiError(String error, String path) {
            this.error = error;
            this.path = path;
        }

        public String getError() {
            return error;
        }

        public String getPath() {
            return path;
        }
    }
}
