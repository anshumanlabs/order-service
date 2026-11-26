package com.shopora.order.api;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/orders") public class OrderController {
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@Valid @RequestBody CreateOrderRequest req){return Map.of("message","Order service starter: persistence and checkout orchestration are next","status","PENDING_PAYMENT","items",req.items());}
 @GetMapping("/{orderId}") public Map<String,Object> get(@PathVariable String orderId){return Map.of("orderId",orderId,"status","NOT_IMPLEMENTED","note","Add order database and lifecycle in implementation step");}
 @GetMapping public List<Map<String,Object>> list(){return List.of();}
 public record CreateOrderRequest(@NotBlank String customerId,@NotEmpty List<@Valid Item> items){public record Item(@NotBlank String productId,@Min(1) int quantity){}}
}
