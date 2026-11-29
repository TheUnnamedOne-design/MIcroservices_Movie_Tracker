package com.example.Users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class UserProfileUpdateRequest {

    @NotBlank(message = "Display name cannot be blank")
    @Size(max = 50, message = "Max 50 characters")
    private String displayName;

    @Size(max = 500, message = "Max 500 characters")
    private String bio;

    @Size(max = 10, message = "You can select up to 10 favorite genres")
    private List<String> favouriteGenres;

    private Boolean isProfilePublic;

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
}
