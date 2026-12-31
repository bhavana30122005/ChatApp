package com.example.Backend.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Create upload directories if they don't exist
        createUploadDirectories();

        // Profile pictures
        Path profileUploadDir = Paths.get("uploads/profile");
        String profileUploadPath = profileUploadDir.toFile().getAbsolutePath();
        registry.addResourceHandler("/uploads/profile/**")
                .addResourceLocations("file:" + profileUploadPath + "/");

        // Group pictures
        Path groupUploadDir = Paths.get("uploads/groups");
        String groupUploadPath = groupUploadDir.toFile().getAbsolutePath();
        registry.addResourceHandler("/uploads/groups/**")
                .addResourceLocations("file:" + groupUploadPath + "/");
    }

    private void createUploadDirectories() {
        try {
            // Create profile upload directory
            File profileDir = new File("uploads/profile");
            if (!profileDir.exists()) {
                boolean created = profileDir.mkdirs();
                if (created) {
                    System.out.println("✅ Created profile upload directory: " + profileDir.getAbsolutePath());
                }
            }

            // Create group upload directory
            File groupDir = new File("uploads/groups");
            if (!groupDir.exists()) {
                boolean created = groupDir.mkdirs();
                if (created) {
                    System.out.println("✅ Created group upload directory: " + groupDir.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Failed to create upload directories: " + e.getMessage());
        }
    }
}