package com.example.onlinebookstorebackend.repository;
import com.example.onlinebookstorebackend.domain.entity.OrderPublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface OrderDetailRepository extends JpaRepository<OrderPublic, Long> {
    List<OrderPublic> findByUserIdOrderByCreateTimeDesc(Long userId);
}

