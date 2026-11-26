package com.clinicamedicalduarte.sociospro.auth.config;

import com.clinicamedicalduarte.sociospro.auth.service.LoginRateLimitService;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.clinicamedicalduarte.sociospro.shared.utils.HttpUtils.extractClientIp;
import static com.clinicamedicalduarte.sociospro.shared.utils.HttpUtils.writeErrorResponse;

@Component
@RequiredArgsConstructor
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod()) && "/api/v1/auth/login".equals(request.getRequestURI())) {
            String clientIp = extractClientIp(request);

            if (!rateLimitService.tryConsumeGlobal(clientIp)) {
                response.setHeader("Retry-After", "900"); // 15 minutos en segundos
                writeErrorResponse(
                        response,
                        objectMapper,
                        HttpStatus.TOO_MANY_REQUESTS,
                        ErrorCode.AUTH_TOO_MANY_ATTEMPTS,
                        "Too many login attempts, retry in 15 minutes"
                );
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

}
