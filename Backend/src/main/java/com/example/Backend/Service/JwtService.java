package com.example.Backend.Service;

import com.example.Backend.Model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final String JWT_SECRET = "this_is_a_very_long_secret_key_for_jwt_signing_123!";

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    // Access token 15 minutes
    public String createAccessToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail()) // <- yaha email bhejo, ID nahi
                .claim("userId", user.getId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 70))
                .signWith(getSigningKey())
                .compact();
    }

    // Refresh token 7 days
    public String createRefreshToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail()) // <- yaha email bhejo, ID nahi
                .claim("userId", user.getId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 7))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }
    public Long extractUserId(String token) {
        return getClaims(token).get("userId", Long.class);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String emailFromToken = extractUsername(token); // JWT me subject email hai

        // UserDetails ko User me cast karke email compare karenge
        if (userDetails instanceof User user) {
            return emailFromToken.equals(user.getEmail())  // yaha email se compare
                    && getClaims(token).getExpiration().after(new Date());
        }

        return false;
    }


}
