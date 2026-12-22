package com.example.librarymanagement.service;

import com.example.librarymanagement.dto.LoginRequest;
import com.example.librarymanagement.dto.LoginResponse;
import com.example.librarymanagement.entity.Member;
import com.example.librarymanagement.repository.MemberRepository;
import com.example.librarymanagement.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final MemberRepository members;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,
                       MemberRepository members) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        var auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.getEmail().trim(), request.getPassword()));
        Member member = members.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        return new LoginResponse(jwtService.generateToken(member), "Login successful",
                member.getEmail(), member.getRole(), member.getName());
    }
}
