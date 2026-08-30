package com.acmgrade.web.auth;

import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.common.exception.TokenExpiredAppException;
import com.acmgrade.common.exception.TokenInvalidAppException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return List.of("/", "/api/health/ping", "/api/auth/login", "/api/auth/refresh",
                "/swagger-ui.html").contains(path)
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs/")
                || path.startsWith("/actuator/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                UserPrincipal principal = jwtTokenService.toPrincipal(token);
                var authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                MDC.put("username", principal.username());
            } catch (TokenExpiredAppException | TokenInvalidAppException ex) {
                SecurityContextHolder.clearContext();
                request.setAttribute("jwt.error.code",
                        ex instanceof TokenExpiredAppException ? ErrorCode.TOKEN_EXPIRED : ErrorCode.TOKEN_INVALID);
            }
        }
        filterChain.doFilter(request, response);
    }
}
