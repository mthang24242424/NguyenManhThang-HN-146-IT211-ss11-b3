package com.example.bai3.repository;

import com.example.bai3.model.ShoppingCart;

import java.util.Optional;

public interface CartRepository {
    Optional<ShoppingCart> findByUserId(Long userId);

    ShoppingCart save(ShoppingCart cart);
}
