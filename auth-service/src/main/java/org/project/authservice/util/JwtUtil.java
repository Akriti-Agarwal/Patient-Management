//package org.project.authservice.util;
//
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.spec.SecretKeySpec;
//import java.nio.charset.StandardCharsets;
//import java.security.Key;
//import java.util.Base64;
//import java.util.Date;
//@Component
//public class JwtUtil {
//    private final Key secretKey;
//
//    public JwtUtil(@Value("${jwt.secret}") String secret) {
//        byte[] keyBytes = Base64.getDecoder()
//                .decode(secret.getBytes(StandardCharsets.UTF_8));
//        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
//
//    }
//
//    public String generateToken(String email, String role) {
//        return Jwts.builder()
//                .subject(email)
//                .claim("role", role)
//                .issuedAt(new Date())
//                .expiration(new Date(System.currentTimeMillis()+ 1000*60*60*10))
//                .signWith(secretKey)
//                .compact();
//
//
//    }
//}
package org.project.authservice.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.SignatureException;
import java.util.Date;

@Component
public class JwtUtil {
    private final Key secretKey;

    // 1. Fixed the closing brace
    // 2. Changed logic to getBytes() to avoid Base64 decoding errors
    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))
                .signWith(secretKey)
                .compact();
    }
    public boolean validateToken(String token) throws SignatureException {
        try {
            Jwts.parser().verifyWith((SecretKey) secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.out.println("Token validation failed: " + e.getMessage());
            return false; // Token is invalid or expired
        }
        }
    }
