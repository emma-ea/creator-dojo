package org.acme.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.acme.entity.enums.Frequency;

import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Commitment extends PanacheEntity {
    private String name;
    private String description;
    @Enumerated(EnumType.STRING)
    private Frequency frequency;
    private int milestone;

    public static List<Commitment> findFrequency(Frequency frequency) {
        return Commitment.list("frequency", frequency);
    }
}
