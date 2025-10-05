package org.acme.models.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.acme.entity.enums.Status;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPayload {

    private String email;
    private String username;
    private Status status;
    private int stars;

}
