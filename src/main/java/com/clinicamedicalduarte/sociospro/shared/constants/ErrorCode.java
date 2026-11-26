package com.clinicamedicalduarte.sociospro.shared.constants;

/**
 * Codigos estables de error orientados a internacionalizacion (i18n) en el cliente.
 */
public enum ErrorCode {

    // Validacion de formularios (HTTP 400)
    VALIDATION_ERROR,
    VALIDATION_USERNAME_REQUIRED,
    VALIDATION_USERNAME_SIZE,
    VALIDATION_EMAIL_REQUIRED,
    VALIDATION_EMAIL_INVALID,
    VALIDATION_EMAIL_MAX_LENGTH,
    VALIDATION_PASSWORD_REQUIRED,
    VALIDATION_PASSWORD_MIN_LENGTH,

    // Reglas de negocio generales y usuarios (HTTP 400 / 409)
    BAD_REQUEST,
    USER_PASSWORDS_MISMATCH,
    USER_USERNAME_EXISTS,
    USER_EMAIL_EXISTS,

    // Autenticacion y tokens (HTTP 401 / 403 / 429)
    AUTH_INVALID_CREDENTIALS,
    AUTH_ACCOUNT_DISABLED,
    AUTH_TOO_MANY_ATTEMPTS,
    AUTH_UNAUTHORIZED,
    AUTH_FORBIDDEN,
    AUTH_TOKEN_NOT_FOUND,
    AUTH_TOKEN_REVOKED,
    AUTH_TOKEN_EXPIRED,
    AUTH_MISSING_COOKIE,

    // Fallo interno inesperado (HTTP 500)
    INTERNAL_SERVER_ERROR
}
