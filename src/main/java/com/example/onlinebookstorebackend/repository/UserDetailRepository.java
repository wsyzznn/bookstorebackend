package com.example.onlinebookstorebackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.onlinebookstorebackend.domain.entity.UserPublic;

import java.util.Optional;

public interface UserDetailRepository extends JpaRepository<UserPublic, Long> {
    Optional<UserPublic> findByUsername(String username);
}
