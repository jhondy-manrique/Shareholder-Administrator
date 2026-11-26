package com.clinicamedicalduarte.sociospro.auth.controller;

import com.clinicamedicalduarte.sociospro.auth.record.AuthResponseDTO;
import com.clinicamedicalduarte.sociospro.auth.record.LoginRequestDTO;
import com.clinicamedicalduarte.sociospro.auth.record.LoginResponseDTO;
import com.clinicamedicalduarte.sociospro.auth.record.RefreshAccessTokenResponseDTO;
import com.clinicamedicalduarte.sociospro.auth.service.AuthService;
import com.clinicamedicalduarte.sociospro.auth.service.CookieService;
import com.clinicamedicalduarte.sociospro.auth.service.RefreshTokenService;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.record.ApiMessageDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.clinicamedicalduarte.sociospro.shared.utils.HttpUtils.extractClientIp;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CookieService cookieService;
    private final RefreshTokenService refreshTokenService;
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest,HttpServletRequest request) {

        String clientIp = extractClientIp(request);

        LoginResponseDTO loginResponseDTO = authService.authenticateUser(loginRequest, clientIp);

        ResponseCookie accessTokenCookie = cookieService.createAccessTokenCookie(loginResponseDTO.accessToken());
        ResponseCookie refreshTokenCookie = cookieService.createRefreshTokenCookie(loginResponseDTO.refreshToken(), loginRequest.rememberMe());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(loginResponseDTO.authResponseDTO());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiMessageDTO> logout(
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
                .body(new ApiMessageDTO(SuccessCode.AUTH_LOGOUT_SUCCESS.name(), "Logout successful"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refreshAccessToken(
            @CookieValue(name = CookieService.REFRESH_TOKEN_COOKIE) String refreshToken
    ){

        RefreshAccessTokenResponseDTO responseDTO = authService.refreshAccessToken(refreshToken);
        ResponseCookie accessTokenCookie = cookieService.createAccessTokenCookie(responseDTO.accessToken());


        return ResponseEntity.status(200)
                .header(HttpHeaders.SET_COOKIE,accessTokenCookie.toString()).body(responseDTO.authResponseDTO());
    }
}
