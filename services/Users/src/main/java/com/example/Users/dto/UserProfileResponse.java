package com.example.Users.dto;

import com.example.Users.entities.UserCredential;

import java.time.Instant;
import java.util.List;

public class UserProfileResponse {

    private String username;
    private String displayName;
    private String bio;
    private List<String> favouriteGenres;
    private Boolean isProfilePublic;
    private Instant memberSince;

    public UserProfileResponse() {
    }

    public UserProfileResponse(String username, String displayName, String bio, List<String> favouriteGenres, Boolean isProfilePublic, Instant memberSince) {
        this.username = username;
        this.displayName = displayName;
        this.bio = bio;
        this.favouriteGenres = favouriteGenres;
        this.isProfilePublic = isProfilePublic;
        this.memberSince = memberSince;
    }

    public static UserProfileResponse fromEntity(UserCredential entity) {
        if (entity == null) {
            return null;
        }
        return new UserProfileResponse(
                entity.getUsername(),
                entity.getDisplayName(),
                entity.getBio(),
                entity.getFavouriteGenres(),
                entity.getIsProfilePublic(),
                entity.getCreatedAt()
        );
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getFavouriteGenres() {
        return favouriteGenres;
    }

    public void setFavouriteGenres(List<String> favouriteGenres) {
        this.favouriteGenres = favouriteGenres;
    }

    public Boolean getIsProfilePublic() {
        return isProfilePublic;
    }

    public void setIsProfilePublic(Boolean isProfilePublic) {
        this.isProfilePublic = isProfilePublic;
    }

    public Instant getMemberSince() {
        return memberSince;
    }

    public void setMemberSince(Instant memberSince) {
        this.memberSince = memberSince;
    }
}
