package com.example.demo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import com.example.demo.services.JwtService;
import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final JwtService jwtService;


    public JwtAuthenticationFilter(
            JwtService jwtService,
            HandlerExceptionResolver handlerExceptionResolver
    ) {
        this.jwtService = jwtService;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        System.out.println("URI: " + request.getRequestURI());

        String userIdHeader = request.getHeader("X-User-ID");
        String userRoleHeader = request.getHeader("X-User-Role");

        if (userIdHeader == null || userRoleHeader == null) {
            final String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try {
                    final String jwt = authHeader.substring(7);
                    userIdHeader = jwtService.extractUsername(jwt);
                    userRoleHeader = jwtService.extractClaim(jwt, claims -> claims.get("role", String.class));
                    
                    if (jwtService.isTokenValid(jwt)) {
                        System.out.println(" User-Service: Token validat direct (ID: " + userIdHeader + ", Rol: " + userRoleHeader + ")");
                    } else {
                        userIdHeader = null;
                        userRoleHeader = null;
                    }
                } catch (Exception e) {
                    System.err.println("User-Service: Eroare la validarea tokenului: " + e.getMessage());
                    userIdHeader = null;
                    userRoleHeader = null;
                }
            }
        }

        if (userIdHeader != null && userRoleHeader != null) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null) {
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + userRoleHeader));

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userIdHeader,
                                null,
                                authorities
                        );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                System.out.println("User-Service: Autentificat (ID: " + userIdHeader + ", Rol: " + userRoleHeader + ")");
            }

            filterChain.doFilter(request, response);
            return;
        }

        System.out.println("User-Service: Autentificare eșuată - lipsă headere și token valid.");

        filterChain.doFilter(request, response);

    }
    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        return request.getServletPath().startsWith("/people/from-auth") || request.getServletPath().startsWith("/people/internal");
    }
}