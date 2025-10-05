package org.acme.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ActivityPost extends PanacheEntity {
    @ManyToOne
    @JoinColumn
    private UserCommitment userCommitment;
    private LocalDateTime timestamp;
    private String contentUrl;
}
