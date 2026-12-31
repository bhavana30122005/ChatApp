package com.example.Backend.Controller;

import com.example.Backend.DTO.LoginDTO;
import com.example.Backend.DTO.LoginResponseDTO;
import com.example.Backend.DTO.SignupDto;
import com.example.Backend.DTO.SignupResponseDTO;
import com.example.Backend.Service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<SignupResponseDTO> signUp(@RequestBody SignupDto signUpDto) {
        try {
            SignupResponseDTO response = authService.signup(signUpDto);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            SignupResponseDTO errorResponse = new SignupResponseDTO();
            errorResponse.setMessage(e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginDTO loginDto) {
        try {
            System.out.println("🔐 Login request for: " + loginDto.getEmail());
            LoginResponseDTO response = authService.login(loginDto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            e.printStackTrace();
            LoginResponseDTO errorResponse = new LoginResponseDTO();
            errorResponse.setEmail(loginDto.getEmail());
            return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "X-Session-ID", required = false) String sessionId) {
        try {
            authService.logout(sessionId);
            return ResponseEntity.ok("Logged out successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refreshToken(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader(value = "X-Session-ID", required = false) String sessionId) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            String refreshToken = authHeader.substring(7);
            LoginResponseDTO response = authService.refreshToken(refreshToken, sessionId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }
}