package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderRequest;
import com.example.orderservice.dto.ProductDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Core order service managing in-memory orders.
 * Validates product existence and stock via ProductClient before accepting orders.
 */
@Service
public class OrderService {

    private final ProductClient productClient;
    private final ConcurrentHashMap<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public OrderService(ProductClient productClient) {
        this.productClient = productClient;
    }

    /**
     * Places a new order after validating product availability.
     *
     * @param request an order creation request
     * @return the confirmed order
     * @throws IllegalArgumentException if productId is invalid or insufficient stock
     * @throws org.springframework.web.client.ResourceAccessException if product-service is down
     */
    public Order placeOrder(OrderRequest request) {
        Long productId = request.getProductId();
        ProductDto product = productClient.getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Invalid product ID: " + productId);
        }
        if (product.getAvailableStock() < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for product ID: " + productId);
        }

        long newOrderId = idGenerator.getAndIncrement();
        Order order = new Order();
        order.setId(newOrderId);
        order.setCustomerName(request.getCustomerName());
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(product.getPrice() * request.getQuantity());
        order.setStatus("CONFIRMED");

        orders.put(newOrderId, order);
        return order;
    }

    /**
     * Returns a list of all existing orders.
     */
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    /**
     * Finds an order by its unique identifier.
     *
     * @param id the order ID
     * @return the order, or null if not found
     */
    public Order getOrderById(Long id) {
        return orders.get(id);
    }

    /**
     * Returns the status of an order by its unique identifier.
     *
     * @param id the order ID
     * @return the order status, or null if not found
     */
    public String getStatus(Long id) {
        Order order = getOrderById(id);
        return (order != null) ? order.getStatus() : null;
    }
}
