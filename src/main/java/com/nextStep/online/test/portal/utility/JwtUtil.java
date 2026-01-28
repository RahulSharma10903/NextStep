package com.nextStep.online.test.portal.utility;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import com.nextStep.online.test.portal.constant.AppConstant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${security.secret.key}")
    private String SECRET_KEY;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateTokenForExamLogin(String email,Long examId, LocalDateTime endTime, long durationInSeconds) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(AppConstant.END_TIME_CLAIM, endTime.toString());
        claims.put(AppConstant.EXAM_ID_CLAIM,examId);
        return createToken(claims, email, durationInSeconds);
    }

    public String generateTokenForAdminLogin(String email, long durationInSeconds) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, email, durationInSeconds);
    }

    public String createToken(Map<String, Object> claims, String subject, Long durationInSeconds) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .header().empty().add(AppConstant.TOKEN_TYPE, AppConstant.JWT)
                .and()
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * durationInSeconds))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public LocalDateTime extractEndTime(String token) {
        String endTimeString = (String) extractAllClaims(token).get(AppConstant.END_TIME_CLAIM);
        return LocalDateTime.parse(endTimeString);
    }

    public Long extractExamId(String token) {
        return Long.parseLong(extractAllClaims(token)
                .get(AppConstant.EXAM_ID_CLAIM)
                .toString());
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        return (!isTokenExpired(token));
    }

}