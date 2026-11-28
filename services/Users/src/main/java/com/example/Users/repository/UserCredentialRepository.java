package com.example.Users.repository;

import com.example.Users.entities.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserCredentialRepository extends JpaRepository<UserCredential, Long> {

    Optional<UserCredential> findByAuthUserId(Long authUserId);

    boolean existsByAuthUserId(Long authUserId);

    Optional<UserCredential> findByUsername(String username);

    boolean existsByUsername(String username);
}
