package com.bai1;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import javax.crypto.SecretKey;

import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {
    private static final String SECRET_KEY = "superSecretKeysuperSecretKey123456";
    private static final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.MINUTES.toMillis(15);

    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    public static void main(String[] args) {
        TokenService tokenService = new TokenService();

        String token = tokenService.generateAccessToken("vinh_user");

        System.out.println("Generated Token:");

        System.out.println(token);

        Claims claims = Jwts.parser().verifyWith(tokenService.key).build().parseSignedClaims(token).getPayload();

        Date issuedAt = claims.getIssuedAt();

        Date expiration = claims.getExpiration();

        long diffMillis = expiration.getTime() - issuedAt.getTime();

        long diffMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);

        System.out.println("Subject: " + claims.getSubject());

        System.out.println("Issued At: " + issuedAt);

        System.out.println("Expiration: " + expiration);

        System.out.println("Token expires after: " + diffMinutes + " minutes");
    }

    public String generateAccessToken(String username) {
        Date now = new Date();

        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);

        return Jwts.builder().subject(username).issuedAt(now).expiration(expiryDate).signWith(key).compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}