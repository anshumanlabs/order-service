package com.shopora.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopora.order.dto.CreateOrderRequest;
import com.shopora.order.dto.OrderItemResponse;
import com.shopora.order.dto.OrderResponse;
import com.shopora.order.dto.ShippingAddressResponse;
import com.shopora.order.model.Order;
import com.shopora.order.model.OrderItem;
import com.shopora.order.model.ShippingAddress;
import com.shopora.order.exception.OrderNotFoundException;
import com.shopora.order.repository.OrderRepository;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        ShippingAddress address = new ShippingAddress(
                request.shippingAddress().fullName(),
                request.shippingAddress().email(),
                request.shippingAddress().phone(),
                request.shippingAddress().address(),
                request.shippingAddress().city(),
                request.shippingAddress().state(),
                request.shippingAddress().pincode()
        );

        List<OrderItem> items = request.items().stream()
                .map(i -> new OrderItem(
                        i.productId(), i.name(), i.image(), i.price(), i.quantity()))
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order(
                request.userId(),
                request.subtotal(),
                request.discount(),
                request.shipping(),
                total,
                request.orderStatus() == null ? "PLACED" : request.orderStatus(),
                request.paymentStatus() == null ? "PENDING" : request.paymentStatus(),
                address,
                items
        );

        order.setCreatedAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String id) {
        Order order = orderRepository.findByIdFetchItems(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse updatePaymentStatus(String orderId, String paymentStatus) {
        Order order = orderRepository.findByIdFetchItems(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.setPaymentStatus(paymentStatus);
        if ("SUCCESS".equalsIgnoreCase(paymentStatus)) {
            order.setOrderStatus("PROCESSING");
        }
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProductId(), i.getName(), i.getImage(),
                        i.getPrice(), i.getQuantity()))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                itemResponses,
                new ShippingAddressResponse(
                        order.getShippingAddress().getFullName(),
                        order.getShippingAddress().getEmail(),
                        order.getShippingAddress().getPhone(),
                        order.getShippingAddress().getAddress(),
                        order.getShippingAddress().getCity(),
                        order.getShippingAddress().getState(),
                        order.getShippingAddress().getPincode()),
                order.getSubtotal(),
                order.getDiscount(),
                order.getShipping(),
                order.getTotal(),
                order.getOrderStatus(),
                order.getPaymentStatus(),
                order.getCreatedAt() == null ? null : order.getCreatedAt().toString()
        );
    }
}
