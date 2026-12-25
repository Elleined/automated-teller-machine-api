package com.elleined.atmmachineapi.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;

@Service
public class JWTService {
  private final String key;
  private final long expiration;
  private final long refreshExpiration;

  public JWTService(
          @Value("${application.security.jwt.secret-key}") String key,
          @Value("${application.security.jwt.expiration}") long expiration,
          @Value("${application.security.jwt.refresh-token.expiration}") long refreshExpiration) {
    this.key = key;
    this.expiration = expiration;
    this.refreshExpiration = refreshExpiration;
  }

  private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  public String generateToken(String email) {
    return this.generateToken(email, expiration);
  }

  public String generateRefreshToken(String email) {
    return generateToken(email, refreshExpiration);
  }

  private String generateToken(String email, long expirationMillis) {
    Instant now = Instant.now();
    return Jwts.builder()
            .claims(new HashMap<>())
            .subject(email)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(expirationMillis)))
            .signWith(getSignInKey())
            .compact();
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    final String email = this.getEmail(token);
    return email.equals(userDetails.getUsername()) && !isTokenExpired(token.substring(7));
  }

  private boolean isTokenExpired(String token) {
    return extractExpiration(token).toInstant().isBefore(Instant.now());
  }

  private Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  private Claims extractAllClaims(String token) {
    return Jwts.parser()
        .verifyWith(getSignInKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private SecretKey getSignInKey() {
    byte[] keyBytes = Decoders.BASE64.decode(key);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public String getEmail(String token) {
    return extractClaim(token.substring(7), Claims::getSubject);
  }
}