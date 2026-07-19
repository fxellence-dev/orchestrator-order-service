package com.example.orderservice.dto;

/**
 * DTO that mirrors the Product returned by product-service.
 * Kept in order-service so it remains fully independent.
 */
public class ProductDto {

    private Long id;
    private String name;
    private String description;
    private double price;
    private int availableStock;

    public ProductDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getAvailableStock() { return availableStock; }
    public void setAvailableStock(int availableStock) { this.availableStock = availableStock; }
}
