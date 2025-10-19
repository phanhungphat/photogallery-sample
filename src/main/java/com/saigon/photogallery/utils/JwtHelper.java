package com.saigon.photogallery.utils;

import com.saigon.photogallery.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwtHelper {
    private final JwtProperties props;
    private SecretKey key;

    @PostConstruct
    void init() {
        byte[] bytes = Decoders.BASE64.decode(props.getSecret());
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    public String generateToken(String subject, String role) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(props.getExpirationMillis());
        return Jwts.builder()
                .subject(subject)
                .issuer(props.getIssuer())
                .audience().add(props.getAudience()).and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .claims(Map.of("role", role))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public String extractSubject(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public String extractRole(String token) {
        Object role = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role");
        return role != null ? role.toString() : null;
    }

    public boolean isValid(String token, String expectedSubject) {
        var payload = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload();
        Date exp = payload.getExpiration();
        return expectedSubject.equals(payload.getSubject()) && exp.after(new Date());
    }
}
