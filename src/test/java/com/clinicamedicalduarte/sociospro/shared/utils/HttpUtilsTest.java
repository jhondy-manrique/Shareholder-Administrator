package com.clinicamedicalduarte.sociospro.shared.utils;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class HttpUtilsTest {

    @Test
    void writeErrorResponseSerializesStandardApiErrorDtoWithCode() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        MockHttpServletResponse response = new MockHttpServletResponse();

        HttpUtils.writeErrorResponse(
                response,
                objectMapper,
                HttpStatus.TOO_MANY_REQUESTS,
                ErrorCode.AUTH_TOO_MANY_ATTEMPTS,
                "Too many login attempts, retry in 15 minutes"
        );

        assertEquals(429, response.getStatus());
        assertTrue(response.getContentType().startsWith("application/json"));

        JsonNode json = objectMapper.readTree(response.getContentAsString());
        assertEquals(429, json.get("status").asInt());
        assertEquals("Too Many Requests", json.get("error").asText());
        assertEquals("AUTH_TOO_MANY_ATTEMPTS", json.get("code").asText());
        assertEquals("Too many login attempts, retry in 15 minutes", json.get("message").asText());
        assertNotNull(json.get("timestamp").asText());
        assertTrue(json.get("validationErrors").isNull());
    }
}
