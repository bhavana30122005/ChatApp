package com.example.Backend.Service;

import com.example.Backend.Model.User;
import com.example.Backend.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/profile/";

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getAllUsersExcept(Long userId) {
        return userRepository.findAllExceptUserId(userId);
    }

    public Optional<User> getById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getCurrentUser(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User updateUser(Long id, String username, String bio, String phone, MultipartFile profilePic) {
        return userRepository.findById(id)
                .map(user -> {
                    if (username != null && !username.isEmpty())
                        user.setUsername(username);
                    if (bio != null)
                        user.setBio(bio);
                    if (phone != null)
                        user.setPhone(phone);

                    if (profilePic != null && !profilePic.isEmpty()) {
                        try {
                            String fileName = saveProfilePicture(profilePic);
                            user.setProfilePicture("/uploads/profile/" + fileName);
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to save profile picture", e);
                        }
                    }

                    User updatedUser = userRepository.save(user);
                    messagingTemplate.convertAndSend("/topic/profile-updates", updatedUser);
                    return updatedUser;
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    private String saveProfilePicture(MultipartFile file) throws IOException {
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR + fileName);
        Files.copy(file.getInputStream(), filePath);

        return fileName;
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public List<User> searchUsers(String searchTerm) {
        return userRepository.searchUsers(searchTerm);
    }

    public void updateLastActive(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setLastActive(new Date());
            userRepository.save(user);
            System.out.println("Last active updated for user: " + userId);
        });
    }

    // ✅ FIXED: Broadcast status to ALL users
    // UserService.java
    public void updateUserStatus(Long userId, boolean active) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setStatusActive(active);
            user.setLastActive(new Date());
            userRepository.save(user);

            Map<String, Object> statusUpdate = new HashMap<>();
            statusUpdate.put("userId", userId);
            statusUpdate.put("online", active);
            statusUpdate.put("lastActive", user.getLastActive());

            // ✅ IMPORTANT: "/topic/status" pe broadcast kar rahe ho na?
            messagingTemplate.convertAndSend("/topic/status", (Object) statusUpdate);

            System.out.println("📡 STATUS BROADCAST to /topic/status: User " + userId + " is now " + (active ? "ONLINE" : "OFFLINE"));
        });
    }
}