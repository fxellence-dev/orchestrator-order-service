package com.example.orderservice.client;

import com.example.orderservice.dto.ProductDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP client that delegates product look-ups to product-service.
 * The base URL is externalized so it can be overridden at deploy time.
 */
@Component
public class ProductClient {

    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    public ProductClient(RestTemplate restTemplate,
                         @Value("${product.service.url}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    /**
     * Fetches a single product by id from product-service.
     *
     * @return the product, or null when the product is not found (404)
     * @throws org.springframework.web.client.ResourceAccessException when product-service is unreachable
     */
    public ProductDto getProductById(Long productId) {
        String url = productServiceUrl + "/products/" + productId;
        try {
            return restTemplate.getForObject(url, ProductDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}
