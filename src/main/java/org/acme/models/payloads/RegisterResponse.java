package org.acme.models.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class RegisterResponse {
    private UserPayload user;
    private String accessToken;
    private String refreshToken;

}
