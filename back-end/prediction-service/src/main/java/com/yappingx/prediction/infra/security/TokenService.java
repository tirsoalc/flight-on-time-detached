package com.yappingx.prediction.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
@Service
public class TokenService {

    @Value("${app.security.token.secret}")
    private String secret;

    @Value("${spring.application.name}")
    private String issuer;

    public String generateToken(UserDetailsImpl user){
        log.debug("Generating JWT token for user: {}", user.getUsername());
        try {
            var algorithm = Algorithm.HMAC256(secret);
            String token = JWT.create()
                    .withIssuer(issuer)
                    .withSubject(user.getUsername())
                    .withExpiresAt(expirationDate())
                    .sign(algorithm);
            log.debug("Successfully generated JWT token for user: {}", user.getUsername());
            return token;
        } catch (JWTCreationException exception){
            log.error("Error generating JWT token for user: {}", user.getUsername(), exception);
            throw  new RuntimeException("Erro ao gerar token jwt", exception);
        }
    }

    public String getSubject(String jwtToken){
        log.debug("Extracting subject from JWT token");
        try {
            var algorithm = Algorithm.HMAC256(secret);
            String subject = JWT.require(algorithm)
                    .withIssuer(issuer)
                    .build()
                    .verify(jwtToken)
                    .getSubject();
            log.debug("Successfully extracted subject from JWT token: {}", subject);
            return subject;

        } catch (JWTVerificationException exception){
            log.error("Invalid or expired JWT token", exception);
            throw new RuntimeException("Token JWT inválido ou expirado!");
        }
    }

    private Instant expirationDate() {
        return LocalDateTime.now().plusHours(12).toInstant(ZoneOffset.of("-03:00"));
    }
}
