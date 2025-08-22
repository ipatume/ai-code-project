package com.example.mvcdemo.security;

import com.example.mvcdemo.model.AppUser;
import com.example.mvcdemo.repo.AppUserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwt;
    private final AppUserRepository users;

    public JwtAuthFilter(JwtUtil jwt, AppUserRepository users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        String token = resolveToken(request);
        if (token != null && !token.isBlank()) {
            try {
                Jws<io.jsonwebtoken.Claims> jws = jwt.parse(token);
                Claims c = jws.getBody();
                String username = c.getSubject();
                Optional<AppUser> userOpt = users.findByUsername(username);
                if (userOpt.isPresent()) {
                    AppUser appUser = userOpt.get();
                    if (!appUser.isLocked() && appUser.isEnabled()) {
                        @SuppressWarnings("unchecked")
                        var authorities = ((java.util.List<String>) c.get("authorities", java.util.List.class))
                                .stream().map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                                .collect(Collectors.toSet());

                        var principal = User.withUsername(username)
                                .password("N/A")
                                .authorities(authorities)
                                .build();

                        var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (Exception ignored) { }
        }

        chain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        // 1) Cookie "ACCESS_TOKEN"
        if (request.getCookies() != null) {
            for (Cookie ck : request.getCookies()) {
                if ("ACCESS_TOKEN".equals(ck.getName())) {
                    return ck.getValue();
                }
            }
        }
        // 2) Authorization: Bearer xxx
        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }
}
