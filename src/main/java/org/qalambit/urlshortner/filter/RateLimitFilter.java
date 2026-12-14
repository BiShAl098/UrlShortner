package org.qalambit.urlshortner.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.service.RateLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;



    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String path = request.getRequestURI();
        boolean isPost = request.getMethod().equals("POST");

        String key = null;
        int limit = 4;
        Duration window = null;

        if (isPost && (path.equals("/api/auth/login") || path.equals("/api/auth/register"))) {
            key = "auth:" + request.getRemoteAddr();
            limit = 5;
            window = Duration.ofMinutes(1);

        } else if (isPost && path.equals("/api/links")) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwtAuth) {
                key = "create:" + jwtAuth.getToken().getSubject();
                limit = 20;
                window = Duration.ofMinutes(1);
            }
        }

        if (key != null && !rateLimiter.allow(key, limit, window)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.setHeader("Retry-After", String.valueOf(window.toSeconds()));
            response.getWriter().write("{\"error\":\"Too many requests, slow down\"}");
            return;
        }

//
//
//        ResponseCookie cookie = ResponseCookie.from("token", jwt)
//                .httpOnly(true)
//                .secure(true)
//                .path("/")
//                .maxAge(Duration.ofHours(1))
//                .sameSite("Lax")
//                .build();
//
//        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        chain.doFilter(request, response);
    }
}