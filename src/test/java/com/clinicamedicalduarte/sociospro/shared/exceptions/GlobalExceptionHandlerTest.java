package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.auth.record.LoginRequestDTO;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.record.ApiErrorDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.validation.Valid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @RestController
    static class ValidationTestController {
        @PostMapping("/test/login")
        public void validateLogin(@Valid @RequestBody LoginRequestDTO dto) {
        }

        @PostMapping("/test/register")
        public void validateRegister(@Valid @RequestBody UserRegisterDTO dto) {
        }
    }

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mockMvc = MockMvcBuilders.standaloneSetup(new ValidationTestController())
                .setControllerAdvice(handler)
                .build();
    }

    @Test
    void validationErrorsReturnStableCodesForRegisterAndPrioritizeNotBlank() throws Exception {
        String payload = """
                {
                  "username": "ab",
                  "email": "invalid-email",
                  "password": ""
                }
                """;

        String responseBody = mockMvc.perform(post("/test/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors.username.code").value("VALIDATION_USERNAME_SIZE"))
                .andExpect(jsonPath("$.validationErrors.email.code").value("VALIDATION_EMAIL_INVALID"))
                .andExpect(jsonPath("$.validationErrors.password.code").value("VALIDATION_PASSWORD_REQUIRED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(responseBody);
        assertEquals("password could not be empty", json.at("/validationErrors/password/message").asText());
    }

    @Test
    void validationErrorsReturnStableCodesForLogin() throws Exception {
        String payload = """
                {
                  "email": "",
                  "password": ""
                }
                """;

        mockMvc.perform(post("/test/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors.email.code").value("VALIDATION_EMAIL_REQUIRED"))
                .andExpect(jsonPath("$.validationErrors.password.code").value("VALIDATION_PASSWORD_REQUIRED"));
    }

    @Test
    void businessAndSecurityExceptionsExposeExpectedErrorCodes() throws Exception {
        ResponseEntity<ApiErrorDTO> mismatch = handler.handleBusinessValidationException(
                new BusinessValidationException(ErrorCode.USER_PASSWORDS_MISMATCH, "Passwords do not match.")
        );
        assertEquals(400, mismatch.getStatusCode().value());
        assertEquals("USER_PASSWORDS_MISMATCH", mismatch.getBody().code());

        ResponseEntity<ApiErrorDTO> dupEmail = handler.handleResourceDuplicatedException(
                new ResourceDuplicatedException(ErrorCode.USER_EMAIL_EXISTS, "This email already exists.")
        );
        assertEquals(409, dupEmail.getStatusCode().value());
        assertEquals("USER_EMAIL_EXISTS", dupEmail.getBody().code());

        ResponseEntity<ApiErrorDTO> badCreds = handler.handleBadCredentialsException(
                new BadCredentialsException("bad")
        );
        assertEquals(401, badCreds.getStatusCode().value());
        assertEquals("AUTH_INVALID_CREDENTIALS", badCreds.getBody().code());

        ResponseEntity<ApiErrorDTO> expired = handler.handleRevokedTokenException(
                new RevokedTokenException(ErrorCode.AUTH_TOKEN_EXPIRED, "This token has expired")
        );
        assertEquals(401, expired.getStatusCode().value());
        assertEquals("AUTH_TOKEN_EXPIRED", expired.getBody().code());

        ResponseEntity<ApiErrorDTO> disabled = handler.handleDisabledException(
                new DisabledException("User is disabled")
        );
        assertEquals(403, disabled.getStatusCode().value());
        assertEquals("AUTH_ACCOUNT_DISABLED", disabled.getBody().code());

        ResponseEntity<ApiErrorDTO> tooMany = handler.handleTooManyAttemptsException(
                new TooManyAttemptsException(ErrorCode.AUTH_TOO_MANY_ATTEMPTS, "Too many login attempts, retry in 15 minutes")
        );
        assertEquals(429, tooMany.getStatusCode().value());
        assertEquals("900", tooMany.getHeaders().getFirst("Retry-After"));
        assertEquals("AUTH_TOO_MANY_ATTEMPTS", tooMany.getBody().code());

        Method dummyMethod = ValidationTestController.class.getMethod("validateLogin", LoginRequestDTO.class);
        MethodParameter parameter = new MethodParameter(dummyMethod, 0);
        ResponseEntity<ApiErrorDTO> missingCookie = handler.handleMissingCookieException(
                new MissingRequestCookieException("refresh_token", parameter)
        );
        assertEquals(401, missingCookie.getStatusCode().value());
        assertEquals("AUTH_MISSING_COOKIE", missingCookie.getBody().code());

        ResponseEntity<ApiErrorDTO> internal = handler.handleGlobalException(new RuntimeException("boom"));
        assertEquals(500, internal.getStatusCode().value());
        assertEquals("INTERNAL_SERVER_ERROR", internal.getBody().code());

        ResponseEntity<ApiErrorDTO> conflict = handler.handleDataIntegrityViolationException(
                new DataIntegrityViolationException("unique violation")
        );
        assertEquals(409, conflict.getStatusCode().value());
        assertEquals("RESOURCE_CONFLICT", conflict.getBody().code());
    }
}
