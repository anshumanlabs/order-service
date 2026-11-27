package com.shopora.order.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {
  @Id private String id;

  @Column(nullable = false)
  private String userId;

  @Column(nullable = false)
  private BigDecimal subtotal = BigDecimal.ZERO;

  @Column(nullable = false)
  private BigDecimal discount = BigDecimal.ZERO;

  @Column(nullable = false)
  private BigDecimal shipping = BigDecimal.ZERO;

  @Column(nullable = false)
  private BigDecimal total = BigDecimal.ZERO;

  @Column(nullable = false)
  private String orderStatus = "PLACED";

  @Column(nullable = false)
  private String paymentStatus = "PENDING";

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();

  @Embedded private ShippingAddress shippingAddress;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();

  public Order() {}

  public Order(
      String userId,
      BigDecimal subtotal,
      BigDecimal discount,
      BigDecimal shipping,
      BigDecimal total,
      String orderStatus,
      String paymentStatus,
      ShippingAddress shippingAddress,
      List<OrderItem> items) {
    this.id = UUID.randomUUID().toString();
    this.userId = userId;
    this.subtotal = subtotal;
    this.discount = discount;
    this.shipping = shipping;
    this.total = total;
    this.orderStatus = orderStatus;
    this.paymentStatus = paymentStatus;
    this.shippingAddress = shippingAddress;
    if (items != null) {
      this.items = items;
      this.items.forEach(i -> i.setOrder(this));
    }
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public BigDecimal getSubtotal() {
    return subtotal;
  }

  public void setSubtotal(BigDecimal subtotal) {
    this.subtotal = subtotal;
  }

  public BigDecimal getDiscount() {
    return discount;
  }

  public void setDiscount(BigDecimal discount) {
    this.discount = discount;
  }

  public BigDecimal getShipping() {
    return shipping;
  }

  public void setShipping(BigDecimal shipping) {
    this.shipping = shipping;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public void setTotal(BigDecimal total) {
    this.total = total;
  }

  public String getOrderStatus() {
    return orderStatus;
  }

  public void setOrderStatus(String orderStatus) {
    this.orderStatus = orderStatus;
  }

  public String getPaymentStatus() {
    return paymentStatus;
  }

  public void setPaymentStatus(String paymentStatus) {
    this.paymentStatus = paymentStatus;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public ShippingAddress getShippingAddress() {
    return shippingAddress;
  }

  public void setShippingAddress(ShippingAddress shippingAddress) {
    this.shippingAddress = shippingAddress;
  }

  public List<OrderItem> getItems() {
    return items;
  }

  public void setItems(List<OrderItem> items) {
    this.items = items;
  }
}
