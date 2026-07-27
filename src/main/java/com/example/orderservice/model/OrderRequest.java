package com.example.orderservice.model;

import java.util.List;

public class OrderRequest {
    private List<Order.OrderItem> items;

    public OrderRequest() {}

    public List<Order.OrderItem> getItems() {
        return items;
    }

    public void setItems(List<Order.OrderItem> items) {
        this.items = items;
    }
}