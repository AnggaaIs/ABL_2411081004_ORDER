package com.angga.order.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Semua endpoint order wajib punya token JWT.
 * Pakai interceptor (bukan filter) supaya ResponseStatusException
 * otomatis di-handle Spring jadi JSON 401.
 */
@Configuration
public class AuthConfig implements WebMvcConfigurer {

  private final SecretKey key;

  public AuthConfig(@Value("${app.jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new HandlerInterceptor() {
      @Override
      public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
          throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token tidak ada");
        }

        String token = header.substring(7);

        try {
          var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();

          if (!"pelanggan".equals(claims.get("role", String.class))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akses ditolak, role bukan pelanggan");
          }
        } catch (JwtException e) {
          throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token tidak valid");
        }

        return true;
      }
    }).addPathPatterns("/api/**").excludePathPatterns("/api/order/tambah");
  }
}
