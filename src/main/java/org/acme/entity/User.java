package org.acme.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.acme.entity.enums.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Entity
@Table(name = "Creator")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class User extends PanacheEntity {

    private String username;
    @Column(unique = true)
    private String email;
    private String passwordHash;
    private int stars;
    @Enumerated(EnumType.STRING)
    private Status status;
    private String refreshToken;
    private LocalDate refreshExpiry;
    private LocalDateTime lastLogin;

    public static Optional<User> findByEmail(String email) {
        return User.find("email", email).firstResultOptional();
    }

}
