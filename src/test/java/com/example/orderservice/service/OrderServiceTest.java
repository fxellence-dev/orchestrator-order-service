package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.ProductDto;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Mock
    private ProductClient productClient;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderService(productClient);
    }

    @Test
    void placeOrder_succeeds_when_quantity_is_well_under_cap() {
        // Given
        long productId = 1L;
        int availableStock = 50;
        int requestedQuantity = 5;

        ProductDto product = createProductDto(productId, "Product A", 10.0, availableStock);
        when(productClient.getProductById(productId)).thenReturn(product);

        OrderRequest request = new OrderRequest();
        request.setProductId(productId);
        request.setCustomerName("John Doe");
        request.setQuantity(requestedQuantity);

        // When
        Order order = orderService.placeOrder(request);

        // Then
        assertThat(order).isNotNull();
        assertThat(order.getQuantity()).isEqualTo(requestedQuantity);
    }

    @Test
    void placeOrder_rejects_order_when_quantity_exceeds_20_percent_cap() {
        // Given
        long productId = 1L;
        int availableStock = 50; // => 20% cap = 10 units
        int requestedQuantity = 15;

        ProductDto product = createProductDto(productId, "Product A", 10.0, availableStock);
        when(productClient.getProductById(productId)).thenReturn(product);

        OrderRequest request = new OrderRequest();
        request.setProductId(productId);
        request.setCustomerName("John Doe");
        request.setQuantity(requestedQuantity);

        // When & Then
        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order quantity " + requestedQuantity)
                .hasMessageContaining("maximum allowed quantity 10")
                .hasMessageContaining("20% of available stock " + availableStock);
    }

    @Test
    void placeOrder_rejects_order_when_stock_insufficient_even_without_cap_check() {
        // Given
        long productId = 1L;
        int availableStock = 5;
        int requestedQuantity = 10; // Exceeds availableStock but less than 20% cap of 100

        ProductDto product = createProductDto(productId, "Product A", 10.0, availableStock);
        when(productClient.getProductById(productId)).thenReturn(product);

        OrderRequest request = new OrderRequest();
        request.setProductId(productId);
        request.setCustomerName("John Doe");
        request.setQuantity(requestedQuantity);

        // When & Then
        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient stock")
                .hasMessageContaining("Requested: " + requestedQuantity)
                .hasMessageContaining("Available: " + availableStock);
    }

    @Test
    void placeOrder_handles_low_stock_edge_case_where_cap_clamps_to_one() {
        // Given
        long productId = 1L;
        int availableStock = 3; // => 20% = 0.6 -> floored to 0 -> clamped to 1 unit cap
        int validQuantity = 1;
        int invalidQuantity = 2;

        ProductDto product = createProductDto(productId, "Low Stock Item", 20.0, availableStock);
        when(productClient.getProductById(productId)).thenReturn(product);

        OrderRequest validRequest = new OrderRequest();
        validRequest.setProductId(productId);
        validRequest.setCustomerName("Alice");
        validRequest.setQuantity(validQuantity);

        OrderRequest invalidRequest = new OrderRequest();
        invalidRequest.setProductId(productId);
        invalidRequest.setCustomerName("Bob");
        invalidRequest.setQuantity(invalidQuantity);

        // When & Then: Valid quantity should succeed
        Order validOrder = orderService.placeOrder(validRequest);
        assertThat(validOrder).isNotNull();
        assertThat(validOrder.getQuantity()).isEqualTo(validQuantity);

        // Invalid quantity should fail
        assertThatThrownBy(() -> orderService.placeOrder(invalidRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order quantity " + invalidQuantity)
                .hasMessageContaining("maximum allowed quantity 1");
    }

    private ProductDto createProductDto(long id, String name, double price, int availableStock) {
        ProductDto dto = new ProductDto();
        dto.setId(id);
        dto.setName(name);
        dto.setPrice(price);
        dto.setAvailableStock(availableStock);
        return dto;
    }
}
