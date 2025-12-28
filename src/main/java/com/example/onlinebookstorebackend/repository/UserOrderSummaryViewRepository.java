package com.example.onlinebookstorebackend.repository;

import com.example.onlinebookstorebackend.domain.view.UserOrderSummaryView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserOrderSummaryViewRepository extends JpaRepository<UserOrderSummaryView, Long> {
    List<UserOrderSummaryView> findByUserIdOrderByCreateTimeDesc(Long userId);
}
