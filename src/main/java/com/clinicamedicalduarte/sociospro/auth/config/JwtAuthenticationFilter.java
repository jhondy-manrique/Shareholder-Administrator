package com.clinicamedicalduarte.sociospro.auth.config;

import com.clinicamedicalduarte.sociospro.auth.service.CookieService;
import com.clinicamedicalduarte.sociospro.auth.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String jwt = null;

        if (request.getCookies()!=null){
            for (Cookie cookie: request.getCookies()){
                if (cookie.getName().equals(CookieService.ACCESS_TOKEN_COOKIE)){
                    jwt = cookie.getValue();
                    break;
                }
            }
        }

        if (jwt == null){
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String username = jwtService.getUsername(jwt);
            List<String> roles = jwtService.getAuthorities(jwt);

            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            var authToken = new UsernamePasswordAuthenticationToken(username, null ,authorities);

            SecurityContextHolder.getContext().setAuthentication(authToken);
        } catch (JwtException | IllegalArgumentException  e) {
            SecurityContextHolder.clearContext();
        }finally {
            filterChain.doFilter(request, response);
        }
    }
}
