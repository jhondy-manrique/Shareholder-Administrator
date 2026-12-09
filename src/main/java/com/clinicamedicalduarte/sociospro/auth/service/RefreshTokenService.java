package com.clinicamedicalduarte.sociospro.auth.service;

import com.clinicamedicalduarte.sociospro.auth.entity.RefreshToken;
import com.clinicamedicalduarte.sociospro.auth.repository.RefreshTokenRepository;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceNotFoundException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.RevokedTokenException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.TokenNotFoundException;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode.USER_NOT_FOUND;

@Service
@AllArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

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
                .orElseThrow(() -> new TokenNotFoundException(ErrorCode.AUTH_TOKEN_NOT_FOUND, "Token not found"));

        if (token.isRevoked()){
            throw new RevokedTokenException(ErrorCode.AUTH_TOKEN_REVOKED, "This token has been revoked");
        }

        if (token.getExpiryDate().isBefore(Instant.now())){
            throw new RevokedTokenException(ErrorCode.AUTH_TOKEN_EXPIRED, "This token has expired");
        }

        if (!token.getUser().isActive()){
            throw new DisabledException("This account has been disabled, contact with your administrator");
        }

        return token;
    }

    @Transactional
    public void revokeToken(String refreshToken){
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new TokenNotFoundException(ErrorCode.AUTH_TOKEN_NOT_FOUND, "Token not found"));

        token.setRevoked(true);
        refreshTokenRepository.save(token);
    }

    @Transactional
    public void revokeAllRefreshTokensByUserId(Long id){
            refreshTokenRepository.revokeAllTokensByUserId(id);
        };
}
