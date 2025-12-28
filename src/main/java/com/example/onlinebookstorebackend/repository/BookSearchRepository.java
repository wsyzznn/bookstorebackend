package com.example.onlinebookstorebackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.onlinebookstorebackend.domain.entity.BookPublic;


public interface BookSearchRepository extends JpaRepository<BookPublic, Long> {

    @Modifying
    @Query("update BookPublic b set b.stockQuantity = b.stockQuantity - :quantity where b.id = :bookId and b.stockQuantity >= :quantity")
    int deductStock(@Param("bookId") Long bookId, @Param("quantity") Integer quantity);
}
