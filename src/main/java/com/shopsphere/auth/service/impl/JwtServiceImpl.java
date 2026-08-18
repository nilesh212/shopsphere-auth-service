package com.shopsphere.auth.service.impl;

import com.shopsphere.auth.config.JwtProperties;
import com.shopsphere.auth.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {


   private final JwtProperties jwtProperties;

    @Override
    public String generateToken(UserDetails userDetails) {

       Instant issuedAt = Instant.now();

       Instant expiration = issuedAt.plusMillis(jwtProperties.getExpiration());

       return Jwts.builder()
               .subject(userDetails.getUsername())
               .issuedAt(Date.from(issuedAt))
               .expiration(Date.from(expiration))
               .signWith(getSigningKey())
               .compact();
    }

    @Override
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    @Override
    public boolean isTokenValid(String token, UserDetails userDetails) {
        return extractUsername(token).equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    @Override
    public long getExpirationTime() {
        return jwtProperties.getExpiration();
    }

    private Instant extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration).toInstant();
    }

    private boolean isTokenExpired(String token){
        return extractExpiration(token).isBefore(Instant.now());
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Claims extractAllClaims(String token){
       return Jwts.parser()
               .verifyWith(getSigningKey())
               .build()
               .parseSignedClaims(token)
               .getPayload();
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver){
       Claims claims = extractAllClaims(token);
       return claimsResolver.apply(claims);
    }

}
