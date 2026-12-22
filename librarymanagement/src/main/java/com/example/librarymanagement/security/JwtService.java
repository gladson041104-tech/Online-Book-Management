package com.example.librarymanagement.security;

import com.example.librarymanagement.entity.Member;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    // Sessions are local to this server process. A restart invalidates every token.
    private final SecretKey key = Jwts.SIG.HS256.key().build();

    public String generateToken(Member member) {
        Instant now = Instant.now();
        return Jwts.builder().issuer("librarypro")
                .subject(member.getId().toString())
                .claim("version", member.getSessionVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(2, ChronoUnit.HOURS)))
                .signWith(key).compact();
    }

    public Claims verify(String token) {
        return Jwts.parser().verifyWith(key).requireIssuer("librarypro")
                .build().parseSignedClaims(token).getPayload();
    }
}
