package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FileStorageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Set<String> ALLOWED_CV_TYPES = Set.of("application/pdf");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    // Upload CV (PDF only)
    @PostMapping("/upload/cv/{userId}")
    public ResponseEntity<?> uploadCV(
            @PathVariable Integer userId,
            @RequestParam("file") MultipartFile file) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Please upload a valid PDF file."));
            }

            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CV_TYPES.contains(contentType)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only PDF files are allowed for CV."));
            }

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String filename = fileStorageService.storeFile(file, "cv_" + userId);
            user.setCvFilename(filename);
            userRepository.save(user);

            Map<String, String> response = new HashMap<>();
            response.put("message", "CV uploaded successfully");
            response.put("fileName", filename);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "CV upload failed: " + e.getMessage()));
        }
    }

    // Upload Profile Picture (image only)
    @PostMapping("/upload/profile/{userId}")
    public ResponseEntity<?> uploadProfilePicture(
            @PathVariable Integer userId,
            @RequestParam("file") MultipartFile file) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Please upload a valid image file."));
            }

            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only JPEG, PNG, or WebP images are allowed."));
            }

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String filename = fileStorageService.storeFile(file, "profile_" + userId);
            user.setProfilePicture(filename);
            userRepository.save(user);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Profile picture uploaded successfully");
            response.put("fileName", filename);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Profile upload failed: " + e.getMessage()));
        }
    }
}
