package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.ProductDto;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    private OrderService orderService;
    private ProductClient productClient;

    @BeforeEach
    void setUp() {
        productClient = Mockito.mock(ProductClient.class);
        orderService = new OrderService(productClient);

        // Stub the product client to return a valid product
        ProductDto productDto = new ProductDto();
        productDto.setId(1L);
        productDto.setName("Widget");
        productDto.setPrice(9.99);
        productDto.setAvailableStock(100);
        when(productClient.getProductById(1L)).thenReturn(productDto);
    }

    @Test
    void cancelOrder_confirmedOrder_shouldReturnCancelledOrder() {
        // Arrange
        OrderRequest request = new OrderRequest();
        request.setCustomerName("John Doe");
        request.setProductId(1L);
        request.setQuantity(2);

        Order order = orderService.placeOrder(request);
        Long orderId = order.getId();

        // Act
        Order cancelledOrder = orderService.cancelOrder(orderId);

        // Assert
        assertThat(cancelledOrder).isNotNull();
        assertThat(cancelledOrder.getId()).isEqualTo(orderId);
        assertThat(cancelledOrder.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    void cancelOrder_alreadyCancelledOrder_shouldThrowException() {
        // Arrange
        OrderRequest request = new OrderRequest();
        request.setCustomerName("John Doe");
        request.setProductId(1L);
        request.setQuantity(2);

        Order order = orderService.placeOrder(request);
        Long orderId = order.getId();
        orderService.cancelOrder(orderId); // First cancellation

        // Act & Assert
        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order is already cancelled");
    }

    @Test
    void cancelOrder_nonExistentOrder_shouldReturnNull() {
        // Act
        Order result = orderService.cancelOrder(999L);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void getOrderById_afterCancellation_shouldReturnCancelledOrder() {
        // Arrange
        OrderRequest request = new OrderRequest();
        request.setCustomerName("John Doe");
        request.setProductId(1L);
        request.setQuantity(2);

        Order order = orderService.placeOrder(request);
        Long orderId = order.getId();
        orderService.cancelOrder(orderId);

        // Act
        Order retrievedOrder = orderService.getOrderById(orderId);

        // Assert
        assertThat(retrievedOrder).isNotNull();
        assertThat(retrievedOrder.getId()).isEqualTo(orderId);
        assertThat(retrievedOrder.getStatus()).isEqualTo("CANCELLED");
    }
}
