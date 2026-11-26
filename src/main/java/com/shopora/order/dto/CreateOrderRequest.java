package com.shopora.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        String userId,
        List<CreateOrderItem> items,
        CreateShippingAddress shippingAddress,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal shipping,
        BigDecimal total,
        String orderStatus,
        String paymentStatus
) {
    public record CreateOrderItem(String productId, String name, String image, BigDecimal price, int quantity) {}
    public record CreateShippingAddress(String fullName, String email, String phone,
                                        String address, String city, String state, String pincode) {}
}
