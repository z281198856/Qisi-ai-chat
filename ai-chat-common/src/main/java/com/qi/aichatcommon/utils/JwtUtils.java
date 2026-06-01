package com.qi.aichatcommon.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

public class JwtUtils {

    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(
                    "ai-chat-zengsiqi-shi-lishengyu-debaba"
                            .getBytes()
            );

    private static final long EXPIRE =
            1000 * 60 * 60 * 24;

    public static String createToken(
            Map<String, Object> claims
    ) {

        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + EXPIRE
                        )
                )
                .signWith(KEY)
                .compact();
    }

    public static Claims parseToken(
            String token
    ) {

        return Jwts.parserBuilder()
                .setSigningKey(KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}