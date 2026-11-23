
package com.clinicamedicalduarte.sociospro.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey secretKey;

    public JwtService(@Value("${secret.jwt}") String jwtSecretKey){
        this.secretKey = getSigningKey(jwtSecretKey);
    }

    public String getJwt(String username, List<String> roles){

        long jwtExpiration = 10 * 60 * 1000L; // 10 minutos;
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(this.secretKey)
                .compact();
    }

    private SecretKey getSigningKey(String jwtSecretKey) {
        byte[] keyBytes = jwtSecretKey.getBytes(StandardCharsets.UTF_8);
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

 
