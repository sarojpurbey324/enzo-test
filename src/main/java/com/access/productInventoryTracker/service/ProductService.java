package com.access.productInventoryTracker.service;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Helper method to convert Product to ProductDTO
    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategory(),
                product.isAvailable()
        );
    }

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    public List<ProductDTO> getProductsByPriceRange(double minPrice, double maxPrice) {

        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price cannot be greater than maximum price");
        }

        return productRepository.findAllByPriceBetween(minPrice, maxPrice)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }


    public List<ProductDTO> getProductsByAvailability(boolean available) {

        return productRepository.findAllByAvailable(available)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<ProductDTO> getProductsByCategory(String category) {
        Optional<String> categoryOpt = Optional.ofNullable(category);

        if (categoryOpt.isPresent()) {
            return productRepository.findAllByCategory(categoryOpt.get())
                    .stream()
                    .map(this::convertToDTO)
                    .toList();
        }

        return Collections.emptyList();
    }

}