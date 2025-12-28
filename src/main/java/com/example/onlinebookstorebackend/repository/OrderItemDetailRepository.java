package com.example.onlinebookstorebackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


import com.example.onlinebookstorebackend.domain.entity.OrderItemPublic;

public interface OrderItemDetailRepository extends JpaRepository<OrderItemPublic, Long> {
    List<OrderItemPublic> findByOrderId(Long orderId);

    @Query(value = "SELECT COUNT(*) FROM orders o " +
            "JOIN order_items oi ON o.id = oi.order_id " +
            "WHERE o.user_id = :userId AND oi.book_id = :bookId AND o.status = 'SUCCESS'", nativeQuery = true)
    long countUserPurchased(@Param("userId") Long userId, @Param("bookId") Long bookId);
}