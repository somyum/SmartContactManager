package com.smartcontact.manager.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (log.isDebugEnabled()) {
                log.debug("Skipping JWT filter: no Bearer token");
            }
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);
        if (!StringUtils.hasText(token)) {
            if (log.isDebugEnabled()) {
                log.debug("Skipping JWT filter: empty Bearer token");
            }
            filterChain.doFilter(request, response);
            return;
        }

        String username;
        try {
            username = jwtService.extractClaim(token, c -> c.getSubject());
        } catch (Exception e) {
            if (log.isDebugEnabled()) {
                log.debug("JWT extraction failed: invalid token", e);
            }
            filterChain.doFilter(request, response);
            return;
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                if (jwtService.isTokenExpired(token)) {
                    if (log.isDebugEnabled()) {
                        log.debug("JWT token expired for subject: {}", username);
                    }
                    filterChain.doFilter(request, response);
                    return;
                }
            } catch (Exception e) {
                if (log.isDebugEnabled()) {
                    log.debug("JWT validation failed during expiry check", e);
                }
                filterChain.doFilter(request, response);
                return;
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (jwtService.isTokenValid(token, userDetails.getUsername())) {
                if (userDetails.isEnabled()
                        && userDetails.isAccountNonExpired()
                        && userDetails.isAccountNonLocked()
                        && userDetails.isCredentialsNonExpired()) {
                            UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    if (log.isDebugEnabled()) {
                        log.debug("JWT authentication set for user '{}'", username);
                    }
                } else {
                    if (log.isDebugEnabled()) {
                        log.debug("User '{}' not authenticated due to account status flags", username);
                    }
                }
            } else {
                if (log.isDebugEnabled()) {
                    log.debug("Invalid JWT token for user '{}'", username);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        return "/actuator/health".equals(path) || path.startsWith("/api/v1/auth");
    }
}
