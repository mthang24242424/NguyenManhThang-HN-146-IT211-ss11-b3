package com.example.bai3.service;

import com.example.bai3.model.CartItem;
import com.example.bai3.model.Product;
import com.example.bai3.model.ShoppingCart;
import com.example.bai3.repository.CartRepository;
import com.example.bai3.repository.ProductRepository;

import java.math.BigDecimal;

public class ShoppingCartService {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public ShoppingCartService(ProductRepository productRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    public ShoppingCart addProductToCart(Long userId, Long productId, int quantity) {
        validatePositiveQuantity(quantity);
        Product product = getExistingProduct(productId);

        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> new ShoppingCart(userId));

        CartItem item = cart.findItemByProductId(productId).orElse(null);
        int requestedQuantity = item == null ? quantity : item.getQuantity() + quantity;
        validateStock(product, requestedQuantity);

        if (item == null) {
            cart.getItems().add(new CartItem(productId, quantity));
        } else {
            item.setQuantity(requestedQuantity);
        }

        return cartRepository.save(cart);
    }

    public ShoppingCart updateProductQuantity(Long userId, Long productId, int quantity) {
        validatePositiveQuantity(quantity);
        Product product = getExistingProduct(productId);
        validateStock(product, quantity);

        ShoppingCart cart = getExistingCart(userId);
        CartItem item = getExistingCartItem(cart, productId);
        item.setQuantity(quantity);

        return cartRepository.save(cart);
    }

    public ShoppingCart removeProductFromCart(Long userId, Long productId) {
        ShoppingCart cart = getExistingCart(userId);
        CartItem item = getExistingCartItem(cart, productId);
        cart.getItems().remove(item);

        return cartRepository.save(cart);
    }

    public BigDecimal calculateTotal(Long userId) {
        ShoppingCart cart = getExistingCart(userId);

        return cart.getItems().stream()
                .map(item -> {
                    Product product = getExistingProduct(item.getProductId());
                    return product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    }

    private Product getExistingProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    private ShoppingCart getExistingCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Shopping cart not found"));
    }

    private CartItem getExistingCartItem(ShoppingCart cart, Long productId) {
        return cart.findItemByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product is not in shopping cart"));
    }

    private void validateStock(Product product, int requestedQuantity) {
        if (product.getStockQuantity() < requestedQuantity) {
            throw new IllegalArgumentException("Not enough stock for product " + product.getId());
        }
    }
}
