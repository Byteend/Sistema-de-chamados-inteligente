package br.com.chamados.gemini.api;

import br.com.chamados.gemini.service.GeminiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
    public ResponseEntity<ApiError> handleValidationException(HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(new ApiError("O campo 'description' é obrigatório.", request.getRequestURI()));
    }

    public record ApiError(String error, String path) {
    }
}
