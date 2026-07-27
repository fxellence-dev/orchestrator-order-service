package com.example.orderservice.service;

import com.example.orderservice.model.Order;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Order createOrder(Order order) {
        long id = idGenerator.getAndIncrement();
        order.setId(id);
        order.setCreatedAt(LocalDateTime.now());
        orders.put(id, order);
        return order;
    }

    public Optional<Order> getOrderById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> getTopValuedOrdersLast24Hours(int limit) {
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        
        return orders.values().stream()
                .filter(order -> order.getCreatedAt().isAfter(twentyFourHoursAgo))
                .sorted((o1, o2) -> Double.compare(o2.getTotalValue(), o1.getTotalValue()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}