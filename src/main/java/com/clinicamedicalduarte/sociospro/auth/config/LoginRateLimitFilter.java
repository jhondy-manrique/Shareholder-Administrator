package com.clinicamedicalduarte.sociospro.auth.config;

import com.clinicamedicalduarte.sociospro.auth.service.LoginRateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.clinicamedicalduarte.sociospro.shared.utils.HttpUtils.extractClientIp;

@Component
@RequiredArgsConstructor
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimitService rateLimitService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod()) && "/api/v1/auth/login".equals(request.getRequestURI())) {
            String clientIp = extractClientIp(request);

            if (!rateLimitService.tryConsumeGlobal(clientIp)) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setHeader("Retry-After", "900"); // 15 minutos en segundos

                String jsonError = """
                        {
                            "status": 429,
                            "error": "Too Many Requests",
                            "message": "Demasiados intentos de inicio de sesión. Por favor intenta de nuevo en 15 minutos."
                        }
                        """;

                response.getWriter().write(jsonError);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

}