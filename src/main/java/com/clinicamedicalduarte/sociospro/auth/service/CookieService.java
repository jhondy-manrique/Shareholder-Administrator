package com.clinicamedicalduarte.sociospro.auth.service;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class CookieService {

    public static final String ACCESS_TOKEN_COOKIE = "access_token";
    // 10 minutos (10 min * 60 seg)
    private static final Long SHORT_ACCESS_TOKEN_EXPIRATION = 10 * 60L; // 600L
    // 7 días (7 días * 24 horas * 60 min * 60 seg)
    private static final Long LONG_ACCESS_TOKEN_EXPIRATION = 7 * 24 * 60 * 60L; // 604800L


    public ResponseCookie createAccessTokenCookie(String jwt, boolean rememberMe){
        Long expiration = rememberMe ? LONG_ACCESS_TOKEN_EXPIRATION : SHORT_ACCESS_TOKEN_EXPIRATION;
        return ResponseCookie.from(ACCESS_TOKEN_COOKIE, jwt)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(expiration)
                .sameSite("Lax")
                .build();
    }



    public ResponseCookie cleanAccessTokenCookie() {
        return ResponseCookie.from(ACCESS_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }
}
