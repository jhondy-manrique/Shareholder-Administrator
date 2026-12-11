package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.record.ApiErrorDTO;
import com.clinicamedicalduarte.sociospro.shared.record.ValidationErrorDTO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, ErrorCode> VALIDATION_CODE_MAP = Map.of(
            "username.NotBlank", ErrorCode.VALIDATION_USERNAME_REQUIRED,
            "username.Size", ErrorCode.VALIDATION_USERNAME_SIZE,
            "email.NotBlank", ErrorCode.VALIDATION_EMAIL_REQUIRED,
            "email.Email", ErrorCode.VALIDATION_EMAIL_INVALID,
            "email.Size", ErrorCode.VALIDATION_EMAIL_MAX_LENGTH,
            "password.NotBlank", ErrorCode.VALIDATION_PASSWORD_REQUIRED,
            "password.Size", ErrorCode.VALIDATION_PASSWORD_MIN_LENGTH
    );

    // 1. Errores de validacion de campos (@Valid en @RequestBody) -> 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, ValidationErrorDTO> errors = new LinkedHashMap<>();

        // Prioriza NotBlank antes de Size para evitar respuestas aleatorias cuando el campo llega vacio
        ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparingInt(fe -> "NotBlank".equals(fe.getCode()) ? 0 : 1))
                .forEach(fieldError -> errors.putIfAbsent(
                        fieldError.getField(),
                        new ValidationErrorDTO(resolveValidationCode(fieldError), fieldError.getDefaultMessage())
                ));

        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Error",
                ErrorCode.VALIDATION_ERROR.name(),
                "Invalid input data",
                errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // 2. Errores de reglas de negocio (ej. contraseñas no coinciden) -> 400 Bad Request
    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<ApiErrorDTO> handleBusinessValidationException(BusinessValidationException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDTO> handleIllegalArgumentException(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, ex.getMessage());
    }

    // 3. Credenciales incorrectas en el Login -> 401 Unauthorized
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorDTO> handleBadCredentialsException(BadCredentialsException ex) {
        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.AUTH_INVALID_CREDENTIALS,
                "Invalid username or password"
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getErrorCode(),
                ex.getMessage()
        );
    }

    // 4. Error de recursos duplicados -> 409 Conflict
    @ExceptionHandler(ResourceDuplicatedException.class)
    public ResponseEntity<ApiErrorDTO> handleResourceDuplicatedException(ResourceDuplicatedException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getErrorCode(), ex.getMessage());
    }

    // 4b. Colision de integridad en BD (ej. UNIQUE concurrente) -> 409 Conflict
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ErrorCode.RESOURCE_CONFLICT,
                "The resource already exists or violates a data integrity constraint"
        );
    }

    // 5. Token no encontrado -> 401 Unauthorized
    @ExceptionHandler(TokenNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleTokenNotFoundException(TokenNotFoundException ex) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getErrorCode(), ex.getMessage());
    }

    // 6. Token revocado o expirado -> 401 Unauthorized
    @ExceptionHandler(RevokedTokenException.class)
    public ResponseEntity<ApiErrorDTO> handleRevokedTokenException(RevokedTokenException ex) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getErrorCode(), ex.getMessage());
    }

    // 7. Cookie obligatoria ausente -> 401 Unauthorized
    @ExceptionHandler(MissingRequestCookieException.class)
    public ResponseEntity<ApiErrorDTO> handleMissingCookieException(MissingRequestCookieException ex) {
        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.AUTH_MISSING_COOKIE,
                "Required cookie is missing: " + ex.getCookieName()
        );
    }

    // 8. Cuenta deshabilitada -> 403 Forbidden
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiErrorDTO> handleDisabledException(DisabledException ex) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorCode.AUTH_ACCOUNT_DISABLED, ex.getMessage());
    }

    // 9. Demasiados intentos de login por IP + email -> 429 Too Many Requests
    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<ApiErrorDTO> handleTooManyAttemptsException(TooManyAttemptsException ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                ex.getErrorCode().name(),
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", "900")
                .body(response);
    }

    // 10. Cualquier otro error no controlado (Catch-all) -> 500 Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGlobalException(Exception ex) {
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred on the server"
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorDTO> handleMissingRequestParam(MissingServletRequestParameterException ex) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                "Required parameter is missing: " + ex.getParameterName()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDTO> handleMethodArgumentMismatch(MethodArgumentTypeMismatchException ex) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                "Invalid value for parameter: " + ex.getName()
        );
    }

    @ExceptionHandler(ResourceDeactivatedException.class)
    public ResponseEntity<ApiErrorDTO> handleResourceDeactivatedException(ResourceDeactivatedException ex){
        return buildErrorResponse(HttpStatus.BAD_REQUEST,ex.getErrorCode(), ex.getMessage());
    }


    private ResponseEntity<ApiErrorDTO> buildErrorResponse(HttpStatus status, ErrorCode errorCode, String message) {
        ApiErrorDTO response = new ApiErrorDTO(
                status.value(),
                status.getReasonPhrase(),
                errorCode.name(),
                message
        );
        return ResponseEntity.status(status).body(response);
    }



    private String resolveValidationCode(FieldError fieldError) {
        String constraint = fieldError.getCode() != null ? fieldError.getCode() : "INVALID";
        String lookupKey = fieldError.getField() + "." + constraint;
        ErrorCode mapped = VALIDATION_CODE_MAP.get(lookupKey);
        if (mapped != null) {
            return mapped.name();
        }
        return "VALIDATION_" + toUpperSnake(fieldError.getField()) + "_" + toUpperSnake(constraint);
    }

    private String toUpperSnake(String input) {
        return input.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }
}
