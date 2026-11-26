package com.clinicamedicalduarte.sociospro.auth.service;

import com.clinicamedicalduarte.sociospro.auth.entity.RefreshToken;
import com.clinicamedicalduarte.sociospro.auth.record.AuthResponseDTO;
import com.clinicamedicalduarte.sociospro.auth.record.LoginRequestDTO;
import com.clinicamedicalduarte.sociospro.auth.record.LoginResponseDTO;
import com.clinicamedicalduarte.sociospro.auth.record.RefreshAccessTokenResponseDTO;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.TooManyAttemptsException;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
@AllArgsConstructor
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginRateLimitService rateLimitService;

    public LoginResponseDTO authenticateUser(LoginRequestDTO loginRequest, String clientIp){

        if (rateLimitService.isUserBlocked(clientIp , loginRequest.email()) ){
            throw new TooManyAttemptsException(ErrorCode.AUTH_TOO_MANY_ATTEMPTS, "Too many login attempts, retry in 15 minutes");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.email(),
                            loginRequest.password()
                    )
            );

            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            AuthResponseDTO authResponseDTO = new AuthResponseDTO(
                    user.getUsername(),
                    authentication.getName(),
                    roles,
                    SuccessCode.AUTH_LOGIN_SUCCESS.name(),
                    "Authentication successful"
            );

            String accessToken = jwtService.getJwt(email,roles);
            String refreshToken = refreshTokenService.createRefreshToken(user, loginRequest.rememberMe()).getToken();
            rateLimitService.resetUserAttempts(clientIp, loginRequest.email());
            return new LoginResponseDTO(authResponseDTO,accessToken,refreshToken);

        } catch (BadCredentialsException ex) {
        rateLimitService.recordUserFailure(clientIp, loginRequest.email());
        throw ex;
        }
    }

    public RefreshAccessTokenResponseDTO refreshAccessToken(String refreshToken){
        RefreshToken token = refreshTokenService.verifyExpiration(refreshToken);
        User user = token.getUser();

        List<String> roles = user.getRoles().stream()
                .map(role -> "ROLE_" + role.getName())
                .toList();
        String jwt = jwtService.getJwt(user.getEmail(), roles);

        AuthResponseDTO authResponseDTO = new AuthResponseDTO(
                user.getUsername(),
                user.getEmail(),
                roles,
                SuccessCode.AUTH_TOKEN_REFRESHED.name(),
                "Token refreshed successfully");

        return new RefreshAccessTokenResponseDTO(jwt,authResponseDTO);

    }


}
