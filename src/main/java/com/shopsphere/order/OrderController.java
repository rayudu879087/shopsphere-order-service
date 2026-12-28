package com.shopsphere.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {
    private final OrderRepository orders;
    private final OrderEvents events;

    OrderController(OrderRepository orders, OrderEvents events) {
        this.orders = orders;
        this.events = events;
    }

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "healthy", "service", "order-service");
    }

    @PostMapping("/api/v1/orders")
    @ResponseStatus(HttpStatus.CREATED)
    CustomerOrder create(@RequestHeader("X-User-Id") String userId, @RequestBody Map<String, String> body) {
        CustomerOrder order = new CustomerOrder();
        order.setId(UUID.randomUUID().toString());
        order.setUserId(userId);
        order.setAmount(new BigDecimal(body.get("amount")));
        order.setStatus("CREATED");
        orders.save(order);
        events.publish(order);
        return order;
    }

    @GetMapping("/api/v1/orders")
    List<CustomerOrder> mine(@RequestHeader("X-User-Id") String userId) {
        return orders.findByUserId(userId);
    }

    @GetMapping("/api/v1/orders/{id}")
    CustomerOrder get(@PathVariable String id) {
        return orders.findById(id).orElseThrow();
    }

    @PutMapping("/api/v1/orders/{id}/status")
    CustomerOrder status(@PathVariable String id, @RequestBody Map<String, String> body) {
        CustomerOrder order = get(id);
        order.setStatus(body.get("status"));
        orders.save(order);
        events.publish(order);
        return order;
    }
}
