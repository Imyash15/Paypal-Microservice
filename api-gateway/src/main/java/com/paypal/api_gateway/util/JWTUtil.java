package com.paypal.api_gateway.util;

import java.security.Key;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JWTUtil {

    private static final String SECRET_KEY = "KZy7vJk2LDxMbIu8N1UoXn9pR2T4W7a3bD5gH6JkL8M9qP0rS2tV5xY8zB0cD3fG";

    private static Key getSigningKey() {
        return  Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public  static Claims validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
