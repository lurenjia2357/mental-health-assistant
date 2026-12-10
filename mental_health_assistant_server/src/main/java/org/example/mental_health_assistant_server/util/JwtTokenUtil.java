package org.example.mental_health_assistant_server.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;

import jakarta.servlet.http.HttpServletRequest;

import org.example.mental_health_assistant_server.config.JwtConfig;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Date;

@Component
public class JwtTokenUtil implements ApplicationContextAware {
    private static final String ISSUER = "mental_health_assistant_server";
    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) {
        JwtTokenUtil.applicationContext = applicationContext;
    }

    private static JwtConfig getJwtConfig() {
        return applicationContext.getBean(JwtConfig.class);
    }

    public static String generateToken(Long userId, String userName, Integer userType) {
        try {
            JwtConfig jwtConfig = getJwtConfig();
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            Date expirationDate = new Date(System.currentTimeMillis() + jwtConfig.getExpiration());

            return JWT
                    .create()
                    .withClaim("userId", userId)
                    .withClaim("userName", userName)
                    .withClaim("userType", userType)
                    .withExpiresAt(expirationDate)
                    .withIssuedAt(new Date())
                    .withIssuer(ISSUER)
                    .sign(algorithm);
        } catch (Exception e) {
            throw new RuntimeException("生成token失败" + e.getMessage());
        }
    }

    public static String extractTokenFromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        JwtConfig jwtConfig = getJwtConfig();
        String header = request.getHeader(jwtConfig.getHeader());

        if (StringUtils.hasText(header) && header.startsWith(jwtConfig.getTokenPrefix())) {
            return header.substring(jwtConfig.getTokenPrefix().length()).trim();
        }

        return null;
    }

    public static TokenVerificationResult verifyToken(String token) {
        if (token == null || token.isBlank()) {
            return new TokenVerificationResult(
                    false,
                    null,
                    null,
                    null,
                    "token为空"
            );
        }

        try {
            JwtConfig jwtConfig = getJwtConfig();
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            JWTVerifier verifier = JWT.require(algorithm).withIssuer(ISSUER).build();

            DecodedJWT jwt = verifier.verify(token);
            Long userId = jwt.getClaim("userId").asLong();
            String userName = jwt.getClaim("userName").asString();
            Integer userType = jwt.getClaim("userType").asInt();

            return new TokenVerificationResult(true, userId, userName, userType, "token验证成功");
        } catch (JWTVerificationException e) {
            return new TokenVerificationResult(false, null, null, null, "token验证失败" + e.getMessage());
        }
    }

    public static record TokenVerificationResult (
            Boolean valid,
            Long userId,
            String userName,
            Integer userType,
            String message
    ) {}
}
