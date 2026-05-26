package com.example.bai3.repository;

import com.example.bai3.model.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(Long productId);
}
