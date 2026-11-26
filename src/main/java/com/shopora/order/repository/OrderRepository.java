package com.shopora.order.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.shopora.order.model.Order;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByUserId(String userId);

    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdFetchItems(@Param("id") String id);

    Optional<Order> findById(String id);
    boolean existsById(String id);
    void deleteById(String id);
}
