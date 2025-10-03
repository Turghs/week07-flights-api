package com.tuapi.api.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.util.Date;

public class JwtUtil {
    private static final String SECRET = "super-secret-key";

    public static String generate(String subject) {
        return JWT.create()
                .withSubject(subject == null ? "anon" : subject)
                .withIssuedAt(new Date())
                .sign(Algorithm.HMAC256(SECRET));
    }
}