package org.acme.models.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ActivityPostResponse {
    private int commitmentStars;
    private int missedCount;
    private String activityUrl;
    private String commitmentName;
    private String commitmentDescription;
}
