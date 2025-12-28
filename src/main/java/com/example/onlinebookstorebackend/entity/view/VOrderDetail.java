// 文件: VOrderDetail.java
package com.example.onlinebookstorebackend.entity.view;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "v_order_detail_for_entity")
@IdClass(VOrderDetailId.class)
@Data
public class VOrderDetail {
    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Id
    @Column(name = "book_id")
    private Long bookId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "total_price")
    private BigDecimal totalPrice;

    private String status;

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "recipient_phone")
    private String recipientPhone;

    @Column(name = "shipping_address")
    private String shippingAddress;

    @Column(name = "book_title")
    private String bookTitle;

    private Integer quantity;

    @Column(name = "price_at_purchase")
    private BigDecimal priceAtPurchase;

    @Column(name = "item_sub_total")
    private BigDecimal itemSubTotal;

    @Column(name = "book_cover")
    private String bookCover;

    @Column(name = "seller_id")
    private Long sellerId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VOrderDetail that = (VOrderDetail) o;
        return orderId.equals(that.orderId) && bookId.equals(that.bookId);
    }

    @Override
    public int hashCode() {
        return 31 * orderId.hashCode() + bookId.hashCode();
    }
}
