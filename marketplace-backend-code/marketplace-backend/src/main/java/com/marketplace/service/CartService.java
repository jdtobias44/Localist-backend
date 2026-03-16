package com.marketplace.service;

import com.marketplace.model.Cart;
import com.marketplace.model.Product;
import com.marketplace.repository.CartRepository;
import com.marketplace.repository.ProductRepository;
import java.sql.SQLException;

public class CartService {

    private final CartRepository cartRepo;
    private final ProductRepository productRepo;

    public CartService(CartRepository cartRepo, ProductRepository productRepo) {
        this.cartRepo    = cartRepo;
        this.productRepo = productRepo;
    }

    public Cart getCart(int customerId) throws SQLException {
        return cartRepo.getOrCreateCart(customerId);
    }

    public Cart addToCart(int customerId, int productId, int quantity) throws SQLException {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");

        Product product = productRepo.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        if (product.getStock() < quantity) {
            throw new IllegalStateException("Not enough stock. Available: " + product.getStock());
        }

        Cart cart = cartRepo.getOrCreateCart(customerId);
        cartRepo.addOrUpdateItem(cart.getCartId(), productId, quantity);
        return cartRepo.findByCustomerId(customerId).get();
    }

    public Cart updateQuantity(int customerId, int productId, int quantity) throws SQLException {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        Cart cart = cartRepo.getOrCreateCart(customerId);
        cartRepo.updateItemQuantity(cart.getCartId(), productId, quantity);
        return cartRepo.findByCustomerId(customerId).get();
    }

    public Cart removeItem(int customerId, int productId) throws SQLException {
        Cart cart = cartRepo.getOrCreateCart(customerId);
        cartRepo.removeItem(cart.getCartId(), productId);
        return cartRepo.findByCustomerId(customerId).get();
    }

    public void clearCart(int customerId) throws SQLException {
        Cart cart = cartRepo.getOrCreateCart(customerId);
        cartRepo.clearCart(cart.getCartId());
    }
}
