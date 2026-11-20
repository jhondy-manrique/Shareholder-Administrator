package com.clinicamedicalduarte.sociospro.auth.controller;

import com.clinicamedicalduarte.sociospro.auth.entity.RefreshToken;
import com.clinicamedicalduarte.sociospro.auth.record.AuthResponseDTO;
import com.clinicamedicalduarte.sociospro.auth.record.LoginRequestDTO;
import com.clinicamedicalduarte.sociospro.auth.service.CookieService;
import com.clinicamedicalduarte.sociospro.auth.service.JwtService;
import com.clinicamedicalduarte.sociospro.auth.service.RefreshTokenService;
import com.clinicamedicalduarte.sociospro.shared.exceptions.TokenNotFoundException;
import com.clinicamedicalduarte.sociospro.users.entity.Role;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final CookieService cookieService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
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

        String jwt = jwtService.getJwt(email,roles);

        ResponseCookie accessTokenCookie = cookieService.createAccessTokenCookie(jwt);
        ResponseCookie refreshTokenCookie = cookieService.createRefreshTokenCookie(user, loginRequest.rememberMe());

        AuthResponseDTO response = new AuthResponseDTO(
                user.getUsername(),
                authentication.getName(),
                roles,
                "Authentication successful"
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = CookieService.REFRESH_TOKEN_COOKIE, required = false) String refreshToken
    ) {
        if (refreshToken != null) {
            refreshTokenService.revokeToken(refreshToken);
        }


        ResponseCookie cleanAccess = cookieService.cleanAccessTokenCookie();
        ResponseCookie cleanRefresh = cookieService.cleanRefreshTokenCookie();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanAccess.toString())
                .header(HttpHeaders.SET_COOKIE, cleanRefresh.toString())
                .build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refreshAccessToken(
            @CookieValue(name = CookieService.REFRESH_TOKEN_COOKIE) String refreshToken
    ){
        RefreshToken token = refreshTokenService.verifyExpiration(refreshToken);
        User user = token.getUser();

        List<String> roles = user.getRoles().stream()
                .map(role -> "ROLE_" + role.getName())
                .toList();
        String jwt = jwtService.getJwt(user.getEmail(), roles);

        ResponseCookie accessTokenCookie = cookieService.createAccessTokenCookie(jwt);

        AuthResponseDTO authResponseDTO = new AuthResponseDTO(
                user.getUsername(),
                user.getEmail(),
                roles,
                "Token refreshed successfully");

        return ResponseEntity.status(200)
                .header(HttpHeaders.SET_COOKIE,accessTokenCookie.toString()).body(authResponseDTO);
    }
}
