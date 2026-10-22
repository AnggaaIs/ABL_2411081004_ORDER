package com.angga.order.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class ServiceTokenProvider {

  private final SecretKey key;

  public ServiceTokenProvider(@Value("${app.jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String token() {
    Date now = new Date();
    return Jwts.builder()
        .subject("order-service")
        .claim("role", "admin")
        .issuedAt(now)
        .expiration(new Date(now.getTime() + 600_000L))
        .signWith(key)
        .compact();
  }
}
