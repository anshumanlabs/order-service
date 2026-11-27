package com.shopora.order.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.shopora.order.dto.CreateOrderRequest;
import com.shopora.order.dto.OrderResponse;
import com.shopora.order.service.OrderService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private OrderService orderService;

  private CreateOrderRequest request() {
    return new CreateOrderRequest(
        "user-1",
        List.of(
            new CreateOrderRequest.CreateOrderItem(
                "p-1", "Widget", "img.png", new BigDecimal("100.00"), 2)),
        new CreateOrderRequest.CreateShippingAddress(
            "A", "a@b.com", "9999999999", "addr", "city", "state", "123456"),
        new BigDecimal("100.00"),
        BigDecimal.ZERO,
        new BigDecimal("0.00"),
        new BigDecimal("100.00"),
        null,
        null);
  }

  private OrderResponse response() {
    return new OrderResponse(
        "ord-1",
        "user-1",
        List.of(),
        null,
        new BigDecimal("100.00"),
        BigDecimal.ZERO,
        BigDecimal.ZERO,
        new BigDecimal("100.00"),
        "PLACED",
        "PENDING",
        "2026-01-01T00:00:00");
  }

  @Test
  void createOrderReturnsCreated() throws Exception {

    when(orderService.createOrder(any())).thenReturn(response());

    mockMvc
        .perform(
            post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value("ord-1"))
        .andExpect(jsonPath("$.paymentStatus").value("PENDING"));
  }

  @Test
  void getOrderReturnsOk() throws Exception {

    when(orderService.getOrder("ord-1")).thenReturn(response());

    mockMvc
        .perform(get("/api/orders/ord-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("ord-1"));
  }

  @Test
  void listByUserIdReturnsOrders() throws Exception {

    when(orderService.getOrdersByUser("user-1")).thenReturn(List.of(response()));

    mockMvc
        .perform(get("/api/orders").param("userId", "user-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("ord-1"));
  }
}
