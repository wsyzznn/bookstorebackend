package com.example.onlinebookstorebackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


import com.example.onlinebookstorebackend.domain.entity.AddressPublic;

public interface AddressDetailRepository extends JpaRepository<AddressPublic, Long> {
    Optional<AddressPublic> findByIdAndUserId(Long id, Long userId);
}

