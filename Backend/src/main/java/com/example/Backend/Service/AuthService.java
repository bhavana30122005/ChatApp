package com.example.Backend.Service;

import com.example.Backend.DTO.LoginDTO;
import com.example.Backend.DTO.LoginResponseDTO;
import com.example.Backend.DTO.SignupDto;
import com.example.Backend.DTO.SignupResponseDTO;
import com.example.Backend.Model.User;
import com.example.Backend.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;  // ✅ Added for broadcast

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SignupResponseDTO signup(SignupDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }

        User user = User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .gender(dto.getGender())
                .phone(dto.getPhone())
                .build();

        User savedUser = userRepository.save(user);

        // ✅ Broadcast new user to all connected clients
        messagingTemplate.convertAndSend("/topic/new-user", savedUser);

        SignupResponseDTO response = new SignupResponseDTO();
        response.setId(savedUser.getId());
        response.setUsername(savedUser.getUsername());
        response.setEmail(savedUser.getEmail());
        response.setFirstName(savedUser.getFirstName());
        response.setLastName(savedUser.getLastName());
        response.setMessage("User registered successfully!");

        return response;
    }

    public LoginResponseDTO login(LoginDTO loginDto) {
        try {
            System.out.println("🔐 Login attempt for: " + loginDto.getEmail());

            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getEmail(),
                            loginDto.getPassword()
                    )
            );

            User user = (User) auth.getPrincipal();
            System.out.println("✅ User authenticated: " + user.getEmail());

            LoginResponseDTO dto = new LoginResponseDTO();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setAccessToken(jwtService.createAccessToken(user));
            dto.setRefreshToken(jwtService.createRefreshToken(user));

            return dto;

        } catch (Exception e) {
            System.err.println("❌ Login failed: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Invalid email or password");
        }
    }

    public void logout(String sessionId) {
        System.out.println("👋 Logout for session: " + sessionId);
    }

    public LoginResponseDTO refreshToken(String refreshToken, String sessionId) {
        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (jwtService.isTokenValid(refreshToken, user)) {
            String newAccessToken = jwtService.createAccessToken(user);

            LoginResponseDTO dto = new LoginResponseDTO();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setAccessToken(newAccessToken);
            dto.setRefreshToken(refreshToken);

            return dto;
        } else {
            throw new RuntimeException("Invalid refresh token");
        }
    }
}