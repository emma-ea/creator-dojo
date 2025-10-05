package org.acme.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Parameters;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.acme.entity.enums.Frequency;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserCommitment extends PanacheEntity {
    @ManyToOne
    @JoinColumn
    private User user;
    @ManyToOne
    @JoinColumn
    private Commitment commitment;
    private LocalDate startDate;
    private LocalDate lastPostedDate;
    private int missedCount;
    private int starsEarned;

    public static List<UserCommitment> findAllByUser(User user) {
        return UserCommitment.list("user", user);
    }

    public static List<UserCommitment> findAllExceptUser(User user) {
        return UserCommitment.list("user != :user", Parameters.with("user", user));
    }

    public static List<UserCommitment> findTodayByFrequency(Frequency frequency) {
        var params = Parameters.with("frequency", frequency).and("today", LocalDate.now());
        return UserCommitment.list("commitment.frequency = :frequency and lastPostedDate = :today", params);
    }

    public static List<UserCommitment> findByFrequency(Frequency frequency) {
        var params = Parameters.with("frequency", frequency);
        return UserCommitment.list("commitment.frequency = :frequency", params);
    }

}
