package inet.bibliotheque.adapter.inbound.rest;

import inet.bibliotheque.common.exception.ResourceNotFoundException;
import inet.bibliotheque.domain.exception.BadRequestDomainException;
import inet.bibliotheque.domain.exception.ConflictDomainException;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.ErrorResponseDTO;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class DefaultDomainToHttpExceptionTranslator {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(ResourceNotFoundException exception) {
        return buildError(HttpStatus.NOT_FOUND, exception.code(), exception.getMessage());
    }

    @ExceptionHandler(ConflictDomainException.class)
    public ResponseEntity<ErrorResponseDTO> handleDomainConflict(ConflictDomainException exception) {
        return buildError(HttpStatus.CONFLICT, exception.code(), exception.getMessage());
    }

    @ExceptionHandler(BadRequestDomainException.class)
    public ResponseEntity<ErrorResponseDTO> handleDomainBadRequest(BadRequestDomainException exception) {
        return buildError(HttpStatus.BAD_REQUEST, exception.code(), exception.getMessage());
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        MethodArgumentNotValidException.class,
        ConstraintViolationException.class
    })
    public ResponseEntity<ErrorResponseDTO> handleBadRequest(Exception exception) {
        return buildError(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", extractMessage(exception));
    }

    private ResponseEntity<ErrorResponseDTO> buildError(
            HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponseDTO().code(code).message(message).timestamp(LocalDateTime.now()));
    }

    private String extractMessage(Exception exception) {
        if (exception instanceof MethodArgumentNotValidException methodArgumentNotValidException) {
            return methodArgumentNotValidException.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
        }
        return exception.getMessage();
    }
}
