package com.example.Backend.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignupResponseDTO {
    private String message;
    private String username;
    private String firstName;
    private String lastName;
    private Long Id;
    private String email;
    private boolean statusActive;
}
