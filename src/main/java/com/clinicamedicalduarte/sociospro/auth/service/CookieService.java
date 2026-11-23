package com.clinicamedicalduarte.sociospro.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CookieService {


    public static final String REFRESH_TOKEN_COOKIE = "refresh_token";

    public static final String ACCESS_TOKEN_COOKIE = "access_token";
    // 10 minutos (10 min * 60 seg)
    private static final Long ACCESS_TOKEN_EXPIRATION = 10 * 60L; // 600L
    // 7 días (7 días * 24 horas * 60 min * 60 seg)
    private static final Long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60L; // 604800L

    private final boolean cookieSecure;

    public CookieService(@Value("${cookie.secure:false}") boolean cookieSecure) {
        this.cookieSecure = cookieSecure;
    }

    public ResponseCookie createAccessTokenCookie(String jwt){
        return buildCookie(ACCESS_TOKEN_COOKIE, jwt, ACCESS_TOKEN_EXPIRATION);
    }

    public ResponseCookie createRefreshTokenCookie(String refreshToken, boolean rememberMe){
        
        Long maxAge = rememberMe ? REFRESH_TOKEN_EXPIRATION: null;
        return buildCookie(REFRESH_TOKEN_COOKIE,refreshToken, maxAge);
    }


    public ResponseCookie cleanAccessTokenCookie() {
        return buildCookie(ACCESS_TOKEN_COOKIE, "", 0L);
    }

    public ResponseCookie cleanRefreshTokenCookie() {
        return buildCookie(REFRESH_TOKEN_COOKIE, "", 0L);
    }

    private ResponseCookie buildCookie(String cookieName , String cookieValue, Long expirationAge) {

        var responseCookie = ResponseCookie.from(cookieName, cookieValue)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite("Lax");

        if (expirationAge != null){
            responseCookie.maxAge(expirationAge);
        }

        return responseCookie.build();
    }

        


}
