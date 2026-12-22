package com.example.librarymanagement.security;

import com.example.librarymanagement.repository.MemberRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final MemberRepository members;

    public JwtAuthenticationFilter(JwtService jwt, MemberRepository members) {
        this.jwt = jwt;
        this.members = members;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                var claims = jwt.verify(header.substring(7));
                var version = claims.get("version", Integer.class);
                members.findById(Long.valueOf(claims.getSubject()))
                        .filter(m -> version != null && m.getSessionVersion() == version.intValue())
                        .ifPresent(m -> {
                            var auth = UsernamePasswordAuthenticationToken.authenticated(
                                    m.getEmail(), null, List.of(new SimpleGrantedAuthority(m.getRole())));
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            } catch (JwtException | IllegalArgumentException invalidToken) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
