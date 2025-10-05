package org.acme.models.payloads;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.acme.entity.enums.Frequency;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitmentRequest {
    private String name;
    private String description;
    private String frequency;
    private int milestone;
    private LocalDate startDate;
}
