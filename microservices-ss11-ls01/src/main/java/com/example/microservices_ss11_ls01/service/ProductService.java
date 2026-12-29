package com.example.microservices_ss11_ls01.service;

import com.example.microservices_ss11_ls01.entity.Product;
import com.example.microservices_ss11_ls01.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Cacheable(value = "products", key = "#productId")
    public Product getProductById(Long productId) {
        System.out.println(">>> Đang truy vấn Database cho product_id = " + productId);
        // Giả lập độ trễ DB ~200ms để dễ quan sát tốc độ lần 1 vs lần 2
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + productId));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @CacheEvict(value = "products", key = "#productId")
    public Product updateProduct(Long productId, Product updated) {
        Product existing = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + productId));

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setImageUrl(updated.getImageUrl());
        existing.setPrice(updated.getPrice());

        System.out.println(">>> Đã cập nhật Database và XÓA CACHE cho product_id = " + productId);
        return productRepository.save(existing);
    }
}