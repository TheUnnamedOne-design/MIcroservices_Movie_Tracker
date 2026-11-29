package com.example.Users.service;

import com.example.Users.dto.UserProfileCreateRequest;
import com.example.Users.dto.UserProfileResponse;
import com.example.Users.dto.UserProfileUpdateRequest;
import com.example.Users.entities.UserCredential;
import com.example.Users.repository.UserCredentialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;

@Service
public class UserService {

    private final UserCredentialRepository userCredentialRepository;

    public UserService(UserCredentialRepository userCredentialRepository) {
        this.userCredentialRepository = userCredentialRepository;
    }

    @Transactional
    public UserProfileResponse createProfile(Long authUserId, UserProfileCreateRequest request) {
        if (userCredentialRepository.existsByAuthUserId(authUserId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A profile already exists for this account");
        }

        if (userCredentialRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username '" + request.getUsername() + "' is already taken");
        }

        UserCredential profile = new UserCredential();
        profile.setAuthUserId(authUserId);
        profile.setUsername(request.getUsername().trim());
        profile.setDisplayName(request.getDisplayName().trim());
        profile.setBio(request.getBio());
        profile.setFavouriteGenres(request.getFavouriteGenres() != null ? request.getFavouriteGenres() : new ArrayList<>());
        profile.setIsProfilePublic(request.getIsProfilePublic() != null ? request.getIsProfilePublic() : true);

        UserCredential savedProfile = userCredentialRepository.save(profile);
        return UserProfileResponse.fromEntity(savedProfile);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByAuthUserId(Long authUserId) {
        UserCredential profile = userCredentialRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found for this account"));

        return UserProfileResponse.fromEntity(profile);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getPublicProfileByUsername(String username) {
        UserCredential profile = userCredentialRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found: " + username));

        if (!Boolean.TRUE.equals(profile.getIsProfilePublic())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This profile is private");
        }

        return UserProfileResponse.fromEntity(profile);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long authUserId, UserProfileUpdateRequest request) {
        UserCredential profile = userCredentialRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found for this account"));

        if (request.getDisplayName() != null && !request.getDisplayName().isBlank()) {
            profile.setDisplayName(request.getDisplayName().trim());
        }

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }

        if (request.getFavouriteGenres() != null) {
            profile.setFavouriteGenres(request.getFavouriteGenres());
        }

        if (request.getIsProfilePublic() != null) {
            profile.setIsProfilePublic(request.getIsProfilePublic());
        }

        UserCredential updatedProfile = userCredentialRepository.save(profile);
        return UserProfileResponse.fromEntity(updatedProfile);
    }

    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        return !userCredentialRepository.existsByUsername(username);
    }
}
