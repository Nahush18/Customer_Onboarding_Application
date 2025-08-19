package com.bank.account.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "Y9h@#f93sL$k21*Qz!vXe5rDpL0mRtNg"; // 32+ chars
    private static final long VALIDITY = 24 * 3600 * 1000; // 1 day

    private Key key() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generateToken(String subject, List<String> roles) {
        return Jwts.builder()
            .setSubject(subject)
            .claim("roles", roles) // Must be ["ROLE_ADMIN"]
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + VALIDITY))
            .signWith(key(), SignatureAlgorithm.HS256)
            .compact();
    }

    public Jws<Claims> parseToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);
    }

    public String getSubject(String token) {
        return parseToken(token).getBody().getSubject();
    }

    public List<String> getRoles(String token) {
        return parseToken(token).getBody().get("roles", List.class);
    }

    public boolean isValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
