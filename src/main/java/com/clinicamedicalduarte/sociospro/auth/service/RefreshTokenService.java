package com.clinicamedicalduarte.sociospro.auth.service;

import com.clinicamedicalduarte.sociospro.auth.entity.RefreshToken;
import com.clinicamedicalduarte.sociospro.auth.repository.RefreshTokenRepository;
import com.clinicamedicalduarte.sociospro.shared.exceptions.RevokedTokenException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.TokenNotFoundException;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@AllArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public RefreshToken createRefreshToken(User user, boolean rememberMe){

        Instant expiryDate = rememberMe ? Instant.now().plus(7, java.time.temporal.ChronoUnit.DAYS) : Instant.now().plus(1, java.time.temporal.ChronoUnit.DAYS);

        String token = UUID.randomUUID().toString();
        RefreshToken rawRefreshToken = new RefreshToken(user, token, expiryDate, false );
        return refreshTokenRepository.save(rawRefreshToken);
    }

    @Transactional(readOnly = true)
    public RefreshToken verifyExpiration(String refreshToken){
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new TokenNotFoundException("function: verifyExpiration --> Token not found"));

        if (token.isRevoked()){
            throw new RevokedTokenException("function: verifyExpiration --> This token has been revoked");
        }

        if (token.getExpiryDate().isBefore(Instant.now())){
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new RevokedTokenException("function: verifyExpiration --> This token has been revoked");
        }

        return token;
    }

    @Transactional
    public void revokeToken(String refreshToken){
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new TokenNotFoundException("token not found"));

        token.setRevoked(true);
        refreshTokenRepository.save(token);
    }
}