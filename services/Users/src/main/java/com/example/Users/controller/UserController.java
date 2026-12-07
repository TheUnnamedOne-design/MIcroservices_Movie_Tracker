package com.example.Users.controller;

import com.example.Users.dto.UserProfileCreateRequest;
import com.example.Users.dto.UserProfileResponse;
import com.example.Users.dto.UserProfileUpdateRequest;
import com.example.Users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.status(HttpStatus.OK).body("User Service is running!");
    }

    @PostMapping("/profile")
    public ResponseEntity<UserProfileResponse> createProfile(
            @RequestHeader("X-User-Id") Long authUserId,
            @Valid @RequestBody UserProfileCreateRequest request
    ) {
        UserProfileResponse response = userService.createProfile(authUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            @RequestHeader("X-User-Id") Long authUserId
    ) {
        UserProfileResponse response = userService.getProfileByAuthUserId(authUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @RequestHeader("X-User-Id") Long authUserId,
            @Valid @RequestBody UserProfileUpdateRequest request
    ) {
        UserProfileResponse response = userService.updateProfile(authUserId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/public/{username}")
    public ResponseEntity<UserProfileResponse> getPublicProfile(
            @PathVariable String username
    ) {
        UserProfileResponse response = userService.getPublicProfileByUsername(username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-username")
    public ResponseEntity<Map<String, Boolean>> checkUsername(
            @RequestParam String username
    ) {
        boolean available = userService.isUsernameAvailable(username);
        return ResponseEntity.ok(Map.of("available", available));
    }
}
