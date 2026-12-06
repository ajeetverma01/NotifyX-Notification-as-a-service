package notifyx_backend.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class JwtService {

    private final String SECRET_KEY =
            "NotifyX-Secret-Key-For-JWT-Generation-2026-123456";

    private final long ACCESS_TOKEN_EXPIRATION = 15 * 60 * 1000;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                SECRET_KEY.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(String email) {

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis() + ACCESS_TOKEN_EXPIRATION
                ))
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken() {

        byte[] randomBytes = new byte[64];
        new SecureRandom().nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
}