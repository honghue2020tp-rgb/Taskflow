package org.example.backend.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class AuthResponse {
    private String message;
    private String refreshToken;
    private String type = "Bearer";
    private String email;
    private String fullName;
    private String token;

    public AuthResponse(String token, String refreshToken,String email, String fullName){
        this.token = token;
        this.refreshToken = refreshToken;
        this.email = email;
        this.fullName = fullName;
    }
}
