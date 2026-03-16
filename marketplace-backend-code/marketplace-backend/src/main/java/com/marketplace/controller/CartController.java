package com.marketplace.controller;

import com.marketplace.model.Cart;
import com.marketplace.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for shopping cart operations.
 *
 * Endpoints:
 *   GET    /api/cart?customerId=X            - view cart
 *   POST   /api/cart/items                   - add item to cart
 *   PUT    /api/cart/items/{productId}        - update item quantity
 *   DELETE /api/cart/items/{productId}        - remove item from cart
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** GET /api/cart?customerId=1 */
    @GetMapping
    public ResponseEntity<?> getCart(@RequestParam int customerId) {
        try {
            Cart cart = cartService.getCart(customerId);
            return ResponseEntity.ok(cart);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** POST /api/cart/items
     *  Body: { "customerId", "productId", "quantity" }
     */
    @PostMapping("/items")
    public ResponseEntity<?> addItem(@RequestBody Map<String, Integer> body) {
        try {
            Cart cart = cartService.addToCart(
                body.get("customerId"),
                body.get("productId"),
                body.get("quantity")
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(cart);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** PUT /api/cart/items/{productId}
     *  Body: { "customerId", "quantity" }
     */
    @PutMapping("/items/{productId}")
    public ResponseEntity<?> updateItem(@PathVariable int productId,
                                        @RequestBody Map<String, Integer> body) {
        try {
            Cart cart = cartService.updateQuantity(body.get("customerId"), productId, body.get("quantity"));
            return ResponseEntity.ok(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** DELETE /api/cart/items/{productId}?customerId=X */
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<?> removeItem(@PathVariable int productId,
                                        @RequestParam int customerId) {
        try {
            Cart cart = cartService.removeItem(customerId, productId);
            return ResponseEntity.ok(cart);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
