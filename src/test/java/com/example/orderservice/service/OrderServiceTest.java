package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.ProductDto;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

public class OrderServiceTest {

    @InjectMocks
    private OrderService orderService;

    @Mock
    private ProductClient productClient;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetStatusConfirmedOrder() {
        // Given
        Long productId = 1L;
        ProductDto productDto = new ProductDto();
        productDto.setId(productId);
        productDto.setName("Test Product");
        productDto.setPrice(10.0);
        productDto.setAvailableStock(5);

        when(productClient.getProductById(productId)).thenReturn(productDto);

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setProductId(productId);
        orderRequest.setQuantity(1);
        orderRequest.setCustomerName("John Doe");

        // When placing an order
        Order placedOrder = orderService.placeOrder(orderRequest);

        // Then assert the status is CONFIRMED
        assertEquals("CONFIRMED", orderService.getStatus(placedOrder.getId()));
        
        // Assert status for unknown orderId is null
        assertNull(orderService.getStatus(999L));
    }
}
