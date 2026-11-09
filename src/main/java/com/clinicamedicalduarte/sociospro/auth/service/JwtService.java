
package com.clinicamedicalduarte.sociospro.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final Long jwtExpiration;

    public JwtService() {
        this.secretKey = getSigningKey();
        this.jwtExpiration = 86400000L;
    }

    public String getJwt(String username, List<String> roles){
        
        String jwt = Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + this.jwtExpiration))
                .signWith(this.secretKey)
                .compact();
        return jwt;
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = "claveSuperSecretaDeLaClinicaMedicalDuarteNovienmbre2026@".getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Claims validateJwt(String jwt){
        return Jwts.parser()
                .verifyWith(this.secretKey)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    public String getUsername(String jwt){
        return validateJwt(jwt).getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> getAuthorities(String jwt){
        return validateJwt(jwt).get("roles", List.class);
    }  
}

 
