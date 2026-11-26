package com.shopora.order.api;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.shopora.order.dto.CreateOrderRequest;
import com.shopora.order.dto.OrderResponse;
import com.shopora.order.service.OrderService;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable String id) {
        return orderService.getOrder(id);
    }

    @GetMapping
    public List<OrderResponse> list(@RequestParam(required = false) String userId) {
        if (userId != null && !userId.isBlank()) {
            return orderService.getOrdersByUser(userId);
        }
        return java.util.Collections.emptyList();
    }

    @PatchMapping("/{id}/payment-status")
    public OrderResponse updatePaymentStatus(@PathVariable String id,
                                             @RequestParam String paymentStatus) {
        return orderService.updatePaymentStatus(id, paymentStatus);
    }
}
