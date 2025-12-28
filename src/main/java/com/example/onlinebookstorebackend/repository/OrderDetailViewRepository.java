package com.example.onlinebookstorebackend.repository;

import com.example.onlinebookstorebackend.domain.view.OrderDetailView;
import com.example.onlinebookstorebackend.domain.view.OrderDetailViewId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderDetailViewRepository extends JpaRepository<OrderDetailView, OrderDetailViewId> {
    List<OrderDetailView> findByOrderId(Long orderId);
}
