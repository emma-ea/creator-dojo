package org.acme.models.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitmentResponse {
    private String name;
    private String description;
    private LocalDate startDate;
    private int stars;
    private String creator;
}
