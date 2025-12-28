package com.example.onlinebookstorebackend.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import com.example.onlinebookstorebackend.common.BusinessException;
import com.example.onlinebookstorebackend.common.CurrentUser;
import com.example.onlinebookstorebackend.common.SessionAttributes;
import com.example.onlinebookstorebackend.domain.entity.AddressPublic;
import com.example.onlinebookstorebackend.domain.entity.OrderPublic;
import com.example.onlinebookstorebackend.domain.entity.OrderItemPublic;
import com.example.onlinebookstorebackend.domain.entity.UserPublic;
import com.example.onlinebookstorebackend.domain.view.OrderDetailView;
import com.example.onlinebookstorebackend.domain.view.UserOrderSummaryView;
import com.example.onlinebookstorebackend.repository.AddressDetailRepository;
import com.example.onlinebookstorebackend.repository.BookSearchRepository;
import com.example.onlinebookstorebackend.repository.OrderDetailViewRepository;
import com.example.onlinebookstorebackend.repository.OrderItemDetailRepository;
import com.example.onlinebookstorebackend.repository.OrderDetailRepository;
import com.example.onlinebookstorebackend.repository.UserOrderSummaryViewRepository;
import com.example.onlinebookstorebackend.repository.UserDetailRepository;
import com.example.onlinebookstorebackend.service.dto.CartItemDto;
import com.example.onlinebookstorebackend.service.dto.OrderDetailDto;
import com.example.onlinebookstorebackend.service.dto.OrderSummaryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderDetailRepository orderRepository;
    private final OrderItemDetailRepository orderItemRepository;
    private final BookSearchRepository bookRepository;
    private final AddressDetailRepository addressRepository;
    private final UserOrderSummaryViewRepository userOrderSummaryViewRepository;
    private final OrderDetailViewRepository orderDetailViewRepository;
    private final UserDetailRepository userRepository;
    private final HttpSession httpSession;

    @Transactional
    public CheckoutResult checkout(CurrentUser currentUser, Long addressId) {
        Map<Long, CartItemDto> cartMap = getCartMap(currentUser.getId());
        if (cartMap.isEmpty()) {
            throw new BusinessException(400, "购物车为空");
        }
        AddressPublic address = addressRepository.findByIdAndUserId(addressId, currentUser.getId())
                .orElseThrow(() -> new BusinessException(403, "非法地址"));
        BigDecimal totalPrice = cartMap.values().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        UserPublic user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new BusinessException(401, "未登录"));
        if (user.getBalance().compareTo(totalPrice) < 0) {
            throw new BusinessException(400, "余额不足");
        }
        OrderPublic order = new OrderPublic();
        order.setUserId(currentUser.getId());
        order.setTotalPrice(totalPrice);
        order.setRecipientName(address.getRecipientName());
        order.setRecipientPhone(address.getPhoneNumber());
        order.setShippingAddress(address.getAddressDetail());
        order.setStatus("SUCCESS");
        order.setCreateTime(LocalDateTime.now());
        OrderPublic savedOrder = orderRepository.save(order);
        cartMap.values().forEach(item -> {
            int updated = bookRepository.deductStock(item.getBookId(), item.getQuantity());
            if (updated == 0) {
                throw new BusinessException(400, "库存不足");
            }
            OrderItemPublic orderItem = new OrderItemPublic();
            orderItem.setOrderId(savedOrder.getId());
            orderItem.setBookId(item.getBookId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPriceAtPurchase(item.getPrice());
            orderItemRepository.save(orderItem);
        });
        user.setBalance(user.getBalance().subtract(totalPrice));
        userRepository.save(user);
        cartMap.clear();
        return new CheckoutResult(savedOrder.getId(), savedOrder.getTotalPrice());
    }

    public List<OrderSummaryDto> getUserOrders(Long userId) {
        List<UserOrderSummaryView> views = userOrderSummaryViewRepository.findByUserIdOrderByCreateTimeDesc(userId);
        List<OrderSummaryDto> summaries = new ArrayList<>();
        for (UserOrderSummaryView view : views) {
            OrderSummaryDto dto = new OrderSummaryDto();
            dto.setOrderId(view.getOrderId());
            dto.setTotalPrice(view.getTotalPrice());
            dto.setStatus(view.getStatus());
            dto.setCreateTime(view.getCreateTime());
            dto.setBookCount(view.getBookCount());
            summaries.add(dto);
        }
        return summaries;
    }

    public List<OrderDetailDto> getOrderDetails(Long orderId, Long userId) {
        OrderPublic order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看该订单");
        }
        List<OrderDetailView> views = orderDetailViewRepository.findByOrderId(orderId);
        List<OrderDetailDto> details = new ArrayList<>();
        for (OrderDetailView view : views) {
            OrderDetailDto dto = new OrderDetailDto();
            dto.setOrderId(view.getOrderId());
            dto.setUserId(view.getUserId());
            dto.setCreateTime(view.getCreateTime());
            dto.setTotalPrice(view.getTotalPrice());
            dto.setStatus(view.getStatus());
            dto.setRecipientName(view.getRecipientName());
            dto.setRecipientPhone(view.getRecipientPhone());
            dto.setShippingAddress(view.getShippingAddress());
            dto.setBookId(view.getBookId());
            dto.setBookTitle(view.getBookTitle());
            dto.setQuantity(view.getQuantity());
            dto.setPriceAtPurchase(view.getPriceAtPurchase());
            dto.setItemSubTotal(view.getItemSubTotal());
            dto.setBookCover(view.getBookCover());
            dto.setSellerId(view.getSellerId());
            details.add(dto);
        }
        return details;
    }

    private Map<Long, CartItemDto> getCartMap(Long userId) {
        Map<Long, Map<Long, CartItemDto>> userCarts = (Map<Long, Map<Long, CartItemDto>>) httpSession.getAttribute(SessionAttributes.CART);
        if (userCarts == null) {
            userCarts = new ConcurrentHashMap<>();
            httpSession.setAttribute(SessionAttributes.CART, userCarts);
        }
        return userCarts.computeIfAbsent(userId, key -> new ConcurrentHashMap<>());
    }

    public record CheckoutResult(Long orderId, BigDecimal totalPrice) { }
}

