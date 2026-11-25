package com.clinicamedicalduarte.sociospro.shared.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Errores de validación de campos (@Valid en @RequestBody) -> 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Error",
                "Invalid input data",
                errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // 2. Errores de reglas de negocio (ej. usuario/correo duplicado o contraseñas no coinciden) -> 400 Bad Request
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDTO> handleIllegalArgumentException(IllegalArgumentException ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // 3. Credenciales incorrectas en el Login -> 401 Unauthorized
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorDTO> handleBadCredentialsException(BadCredentialsException ex) {

        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "Invalid username or password"
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    //4. error de recursos duplicados --> 409 Conflict
    @ExceptionHandler(ResourceDuplicatedException.class)
    public ResponseEntity<ApiErrorDTO> handleResourceDuplicatedException (Exception ex){
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }


    // 5. Cualquier otro error no controlado (Catch-all) -> 500 Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGlobalException(Exception ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "An unexpected error occurred on the server"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // 6. error de token no encontrado ---> 401 UNAUTHORIZED
    @ExceptionHandler(TokenNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> tokenNotFoundException(Exception ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "401 Token Not Found",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // 7. error de token revocado ---> 401 UNAUTHORIZED
    @ExceptionHandler(RevokedTokenException.class)
    public ResponseEntity<ApiErrorDTO> revokedTokenException(Exception ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "401 Token Revoked",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(MissingRequestCookieException.class)
    public ResponseEntity<ApiErrorDTO> handleMissingCookieException(MissingRequestCookieException ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "Required cookie is missing: " + ex.getCookieName()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // 8. Cuenta deshabilitada -> 403 Forbidden
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiErrorDTO> handleDisabledException(DisabledException ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.FORBIDDEN.value(),
                "Forbidden",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    // 9. demasiados intentos de login por ip + email -> 429 Too many attempts
    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<ApiErrorDTO> handleTooManyAttemptsException(TooManyAttemptsException ex) {
        ApiErrorDTO response = new ApiErrorDTO(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                "Too many requests",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", "900")
                .body(response);
    }
}
