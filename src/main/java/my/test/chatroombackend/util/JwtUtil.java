package my.test.chatroombackend.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 7:43 AM
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-expiration}")
    private Long accessExpiration;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes); // 加工为 secretKey
    }

    // 生成 access token
    public String generateAccessToken(String username) {
        HashMap<String, Object> claims = new HashMap<>();
        claims.put("type", "access");
        return createToken(
                claims,
                username,
                accessExpiration
        );
    }

    // 生成 refresh token
    public String generateRefreshToken(String username) {
        HashMap<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        return createToken(
                claims,
                username,
                refreshExpiration
        );
    }

    // 通用 token 生成
    private String createToken(
            Map<String, Object> claims,
            String subject,
            Long expiration
    ) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public String extractType(String token) {
        return extractClaim(
                token,
                claims -> claims.get("type", String.class)
        );
    }

    // claimsResolver 方法返回值 T ，接收参数 Claims
    // eg. claims -> claims.getSubject()
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Boolean validateToken(String token) {
        return !isTokenExpired(token);
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

}
