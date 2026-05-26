package com.example.bai3.service;

import com.example.bai3.model.CartItem;
import com.example.bai3.model.Product;
import com.example.bai3.model.ShoppingCart;
import com.example.bai3.repository.CartRepository;
import com.example.bai3.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {
    private static final Long USER_ID = 1L;
    private static final Long PRODUCT_ID = 10L;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    private ShoppingCartService shoppingCartService;

    @BeforeEach
    void setUp() {
        shoppingCartService = new ShoppingCartService(productRepository, cartRepository);
    }

    @Test
    void addProductToCart_addsNewItemToExistingCart() {
        Product product = product(8);
        ShoppingCart cart = new ShoppingCart(USER_ID);

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 3);

        ArgumentCaptor<ShoppingCart> captor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(USER_ID, captor.getValue().getUserId());
        assertEquals(1, captor.getValue().getItems().size());
        assertEquals(PRODUCT_ID, captor.getValue().getItems().get(0).getProductId());
        assertEquals(3, captor.getValue().getItems().get(0).getQuantity());
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).findByUserId(USER_ID);
    }

    @Test
    void addProductToCart_createsCartWhenCartDoesNotExist() {
        Product product = product(5);

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 2);

        ArgumentCaptor<ShoppingCart> captor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(USER_ID, captor.getValue().getUserId());
        assertEquals(1, captor.getValue().getItems().size());
        assertEquals(2, captor.getValue().getItems().get(0).getQuantity());
    }

    @Test
    void addProductToCart_increasesQuantityWhenItemAlreadyExists() {
        Product product = product(10);
        ShoppingCart cart = new ShoppingCart(USER_ID);
        cart.getItems().add(new CartItem(PRODUCT_ID, 2));

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 4);

        ArgumentCaptor<ShoppingCart> captor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(1, captor.getValue().getItems().size());
        assertEquals(6, captor.getValue().getItems().get(0).getQuantity());
    }

    @Test
    void addProductToCart_throwsWhenQuantityIsNotPositive() {
        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 0));

        verify(productRepository, never()).findById(PRODUCT_ID);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
    }

    @Test
    void addProductToCart_throwsWhenProductDoesNotExist() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 1));

        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository, never()).findByUserId(USER_ID);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
    }

    @Test
    void addProductToCart_throwsWhenRequestedQuantityExceedsStock() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product(2)));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(new ShoppingCart(USER_ID)));

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 3));

        verify(cartRepository, never()).save(any(ShoppingCart.class));
    }

    @Test
    void updateProductQuantity_updatesItemWhenStockIsEnough() {
        Product product = product(10);
        ShoppingCart cart = new ShoppingCart(USER_ID);
        cart.getItems().add(new CartItem(PRODUCT_ID, 2));

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 7);

        ArgumentCaptor<ShoppingCart> captor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(7, captor.getValue().getItems().get(0).getQuantity());
    }

    @Test
    void updateProductQuantity_throwsWhenStockWasReducedByAnotherPurchase() {
        ShoppingCart cart = new ShoppingCart(USER_ID);
        cart.getItems().add(new CartItem(PRODUCT_ID, 5));

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product(4)));

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 7));

        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository, never()).findByUserId(USER_ID);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
    }

    @Test
    void updateProductQuantity_throwsWhenItemIsNotInCart() {
        ShoppingCart cart = new ShoppingCart(USER_ID);

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product(10)));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 1));

        verify(cartRepository, never()).save(any(ShoppingCart.class));
    }

    @Test
    void removeProductFromCart_removesExistingItemWithoutCheckingProductRepository() {
        ShoppingCart cart = new ShoppingCart(USER_ID);
        cart.getItems().add(new CartItem(PRODUCT_ID, 2));
        cart.getItems().add(new CartItem(20L, 1));

        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        ArgumentCaptor<ShoppingCart> captor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(1, captor.getValue().getItems().size());
        assertEquals(20L, captor.getValue().getItems().get(0).getProductId());
        verify(productRepository, never()).findById(PRODUCT_ID);
    }

    @Test
    void removeProductFromCart_allowsRemovingProductDeletedFromSystem() {
        ShoppingCart cart = new ShoppingCart(USER_ID);
        cart.getItems().add(new CartItem(PRODUCT_ID, 1));

        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        ArgumentCaptor<ShoppingCart> captor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(0, captor.getValue().getItems().size());
        verify(productRepository, never()).findById(PRODUCT_ID);
    }

    @Test
    void calculateTotal_usesCurrentProductPrice() {
        ShoppingCart cart = new ShoppingCart(USER_ID);
        cart.getItems().add(new CartItem(PRODUCT_ID, 2));

        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(productRepository.findById(PRODUCT_ID))
                .thenReturn(Optional.of(new Product(PRODUCT_ID, "Keyboard", BigDecimal.valueOf(120), 10)));

        BigDecimal total = shoppingCartService.calculateTotal(USER_ID);

        assertEquals(BigDecimal.valueOf(240), total);
        verify(productRepository).findById(PRODUCT_ID);
    }

    private Product product(int stockQuantity) {
        return new Product(PRODUCT_ID, "Keyboard", BigDecimal.valueOf(100), stockQuantity);
    }
}
