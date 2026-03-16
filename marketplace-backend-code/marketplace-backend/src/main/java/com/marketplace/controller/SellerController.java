package com.marketplace.controller;

import com.marketplace.model.Order;
import com.marketplace.model.Product;
import com.marketplace.service.OrderService;
import com.marketplace.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for the Seller Dashboard.
 * Aggregates seller-specific product and order views in one place.
 *
 * Endpoints:
 *   GET /api/seller/{sellerId}/products   - seller's product listings
 *   GET /api/seller/{sellerId}/orders     - orders containing seller's products
 */
@RestController
@RequestMapping("/api/seller")
public class SellerController {

    private final ProductService productService;
    private final OrderService   orderService;

    public SellerController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService   = orderService;
    }

    /** GET /api/seller/{sellerId}/products */
    @GetMapping("/{sellerId}/products")
    public ResponseEntity<?> getSellerProducts(@PathVariable int sellerId) {
        try {
            List<Product> products = productService.listBySeller(sellerId);
            return ResponseEntity.ok(products);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** GET /api/seller/{sellerId}/orders */
    @GetMapping("/{sellerId}/orders")
    public ResponseEntity<?> getSellerOrders(@PathVariable int sellerId) {
        try {
            List<Order> orders = orderService.getSellerOrders(sellerId);
            return ResponseEntity.ok(orders);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
