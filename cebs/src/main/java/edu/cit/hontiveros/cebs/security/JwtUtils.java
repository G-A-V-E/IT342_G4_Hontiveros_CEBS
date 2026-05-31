package edu.cit.hontiveros.cebs.security;

import edu.cit.hontiveros.cebs.model.TokenType;
import edu.cit.hontiveros.cebs.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtils {

    private final Key key;
    private final long accessTokenTtlMs;
    private final long refreshTokenTtlMs;

    public JwtUtils(
            @Value("${app.jwt.secret:YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXo0NTY3ODkwYWJjZGVmZ2hpamtsbW5vcA==}") String jwtSecret,
            @Value("${app.jwt.access-token-ttl-ms:900000}") long accessTokenTtlMs,
            @Value("${app.jwt.refresh-token-ttl-ms:1209600000}") long refreshTokenTtlMs
    ) {
        this.key = buildSigningKey(jwtSecret);
        this.accessTokenTtlMs = accessTokenTtlMs;
        this.refreshTokenTtlMs = refreshTokenTtlMs;
    }

    public String generateAccessToken(User user) {
        return buildToken(user, TokenType.ACCESS, accessTokenTtlMs);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, TokenType.REFRESH, refreshTokenTtlMs);
    }

    public String extractUsername(String token) {
        return claims(token).getSubject();
    }

    public UUID extractUserId(String token) {
        String userId = claims(token).get("uid", String.class);
        return userId == null ? null : UUID.fromString(userId);
    }

    public String extractJti(String token) {
        return claims(token).getId();
    }

    public TokenType extractTokenType(String token) {
        String tokenType = claims(token).get("typ", String.class);
        return tokenType == null ? null : TokenType.valueOf(tokenType);
    }

    public LocalDateTime extractExpiration(String token) {
        Date expiration = claims(token).getExpiration();
        return expiration == null ? null : LocalDateTime.ofInstant(expiration.toInstant(), ZoneId.systemDefault());
    }

    public boolean isTokenValid(String token) {
        try {
            claims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean isTokenValid(String token, TokenType expectedType) {
        try {
            Claims claims = claims(token);
            TokenType actualType = extractTokenType(token);
            return actualType == expectedType && claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }

    public long getAccessTokenTtlMs() {
        return accessTokenTtlMs;
    }

    public long getRefreshTokenTtlMs() {
        return refreshTokenTtlMs;
    }

    private String buildToken(User user, TokenType tokenType, long ttlMs) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(user.getEmail())
                .claim("uid", user.getId() == null ? null : user.getId().toString())
                .claim("role", user.getRole())
                .claim("typ", tokenType.name())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(ttlMs)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims claims(String token) {
        return parser().parseClaimsJws(token).getBody();
    }

    private Jws<Claims> parse(String token) {
        return parser().parseClaimsJws(token);
    }

    private io.jsonwebtoken.JwtParser parser() {
        return Jwts.parserBuilder().setSigningKey(key).build();
    }

    private Key buildSigningKey(String jwtSecret) {
        try {
            byte[] decoded = Decoders.BASE64.decode(jwtSecret);
            return Keys.hmacShaKeyFor(decoded);
        } catch (Exception ex) {
            return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        }
    }
}