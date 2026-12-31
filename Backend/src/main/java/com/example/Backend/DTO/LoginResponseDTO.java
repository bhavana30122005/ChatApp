package com.example.Backend.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private Long id;
    private String username;
    private String email;
    private boolean statusActive;
    private String accessToken;
    private String refreshToken;
//    private String sessionId;
}