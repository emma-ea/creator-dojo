package org.acme.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.NoArgsConstructor;
import org.acme.entity.User;
import org.acme.util.Functions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.PrivateKey;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class UserService {

    private final Logger logger = LoggerFactory.getLogger(UserService.class);

    public Optional<User> findUser(String email) {
        return User.find(email).firstResultOptional();
    }

    public String issueJwtToken(User user) {

        logger.info("Generating jwt token for user {}", user.getUsername());

        return Jwt.issuer("creatordojo-service")
                .subject(user.id.toString())
                .claim("email", user.getEmail())
                .claim("username", user.getUsername())
                .groups(Set.of("user"))
                .expiresIn(Duration.ofHours(3))
                .sign();
    }

    public User refreshToken(User user) {

        String token = UUID.randomUUID().toString().replaceAll("-", "");
        LocalDate expiry = LocalDate.now().plusDays(5);

        user.setRefreshToken(token);
        user.setRefreshExpiry(expiry);

        return user;
    }

}
