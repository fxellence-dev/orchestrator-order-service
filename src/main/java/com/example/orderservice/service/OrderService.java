package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.ProductDto;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private final Map<Long, Order> orderStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    private final ProductClient productClient;

    public OrderService(ProductClient productClient) {
        this.productClient = productClient;
    }

    public Order placeOrder(OrderRequest request) {
        if (request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        // --- call product-service ---
        ProductDto product = productClient.getProductById(request.getProductId());
        if (product == null) {
            throw new IllegalArgumentException("Product not found with id: " + request.getProductId());
        }
        if (product.getAvailableStock() < request.getQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock for product '" + product.getName() +
                    "'. Requested: " + request.getQuantity() +
                    ", Available: " + product.getAvailableStock());
        }

        // Compute 20% cap, rounded down, min 1
        int maxAllowedQuantity = Math.max((int) Math.floor(product.getAvailableStock() * 0.20), 1);
        if (request.getQuantity() > maxAllowedQuantity) {
            throw new IllegalArgumentException(
                    "Order quantity " + request.getQuantity() +
                    " exceeds maximum allowed quantity " + maxAllowedQuantity +
                    " (20% of available stock " + product.getAvailableStock() + ") for product '" + product.getName() + "'");
        }

        Order order = new Order();
        order.setId(idCounter.getAndIncrement());
        order.setCustomerName(request.getCustomerName());
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(Math.round(product.getPrice() * request.getQuantity() * 100.0) / 100.0);
        order.setStatus("CONFIRMED");

        orderStore.put(order.getId(), order);
        return order;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orderStore.values());
    }

    public Order getOrderById(Long id) {
        return orderStore.get(id);
    }
}
