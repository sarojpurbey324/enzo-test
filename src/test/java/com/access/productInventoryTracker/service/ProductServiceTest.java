package com.access.productInventoryTracker.service;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;

import static org.mockito.Mockito.when;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private List<Product> mockProducts;

    public void setupMockProducts() {
        mockProducts = Arrays.asList(
            new Product(1L, "Laptop", 1500.0, "Electronics", true),
            new Product(2L, "Smartphone", 800.0, "Electronics", false),
            new Product(3L, "Coffee Maker", 100.0, "Home Appliances", true),
            new Product(4L, "Blender", 150.0, "Home Appliances", true),
            new Product(5L, "T-Shirt", 30.0, "Apparel", true),
            new Product(6L, "Jeans", 45.0, "Apparel", true),
            new Product(7L, "Desk Lamp", 89.99, "Home Appliances", false),
            new Product(8L, "Wall Art", 120.0, "Home Decor", true),
            new Product(9L, "Sneakers", 75.0, "Apparel", true),
            new Product(10L, "Wristwatch", 250.0, "Accessories", false),
            new Product(11L, "Backpack", 60.0, "Accessories", true),
            new Product(12L, "Microwave Oven", 99.0, "Home Appliances", false),
            new Product(13L, "Floor Rug", 150.0, "Home Decor", true),
            new Product(14L, "Speaker", 300.0, "Electronics", true),
            new Product(15L, "E-reader", 200.0, "Electronics", false),
            new Product(16L, "Gaming Console", 499.99, "Electronics", true),
            new Product(17L, "Office Chair", 220.0, "Office Supplies", true),
            new Product(18L, "Pen Set", 29.99, "Office Supplies", true),
            new Product(19L, "Mountain Bike", 489.0, "Outdoor", true),
            new Product(20L, "Camping Tent", 270.0, "Outdoor", false)
        );
    }

    @BeforeEach
    void init() {
        setupMockProducts();
    }


    @Test
    public void shouldReturnProductsByCategory() {
        List<Product> electronics = mockProducts.stream()
                        .filter(p -> p.getCategory().equals("Electronics"))
                        .toList();

        when(productRepository.findAllByCategory("Electronics"))
                .thenReturn(electronics);

        List<ProductDTO> result =
                productService.getProductsByCategory("Electronics");

        assertEquals(5, result.size());
    }

    @Test
    public void shouldReturnEmptyListForUnknownCategory() {
        List<Product> electronics = mockProducts.stream()
                        .filter(p -> p.getCategory().equals("Toys"))
                        .toList();

        when(productRepository.findAllByCategory("Toys"))
                .thenReturn(electronics);

        List<ProductDTO> result =
                productService.getProductsByCategory("Toys");

        assertEquals(0, result.size());
    }

    @Test
    public void shouldReturnProductsWithinPriceRange() {

        when(productRepository.findAllByPriceBetween(100, 300))
                .thenReturn(mockProducts.stream()
                        .filter(p -> p.getPrice() >= 100 && p.getPrice() <= 300)
                        .toList());

        List<ProductDTO> result = productService.getProductsByPriceRange(100, 300);
        assertEquals(9, result.size());
    }

    @Test
    public void shouldReturnEmptyListWhenNoProductsInRange() {
        when(productRepository.findAllByPriceBetween(2000, 3000))
                .thenReturn(List.of());
        List<ProductDTO> result = productService.getProductsByPriceRange(2000, 3000);
        assertEquals(0, result.size());
    }

    @Test
    public void shouldReturnAvailableProducts() {
        List<Product> availableProducts = mockProducts.stream()
                        .filter(Product::isAvailable)
                        .toList();

        when(productRepository.findAllByAvailable(true))
                .thenReturn(availableProducts);

        List<ProductDTO> result =
                productService.getProductsByAvailability(true);

        assertEquals(14, result.size());
    }

    @Test
    public void shouldReturnUnavailableProducts() {
        List<Product> availableProducts = mockProducts.stream()
                        .filter(p -> !p.isAvailable())
                        .toList();

        when(productRepository.findAllByAvailable(false))
                .thenReturn(availableProducts);

        List<ProductDTO> result =
                productService.getProductsByAvailability(false);

        assertEquals(6, result.size());
    }

    @Test
    public void shouldReturnAllProducts() {
        when(productRepository.findAll()).thenReturn(mockProducts);
        List<ProductDTO> result = productService.getAllProducts();
        assertEquals(20, result.size());
    }
}