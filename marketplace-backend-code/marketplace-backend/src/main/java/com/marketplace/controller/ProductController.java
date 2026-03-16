package com.marketplace.controller;

import com.marketplace.model.Product;
import com.marketplace.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for product listing, details, and management.
 *
 * Endpoints:
 *   GET    /api/products              - list all active products
 *   GET    /api/products/{id}         - get product details
 *   GET    /api/products?category=X   - filter by category
 *   POST   /api/products              - seller adds a product
 *   PUT    /api/products/{id}         - seller updates a product
 *   DELETE /api/products/{id}         - seller deletes a product
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products  or  GET /api/products?category=Electronics */
    @GetMapping
    public ResponseEntity<?> listProducts(@RequestParam(required = false) String category) {
        try {
            List<Product> products = (category != null && !category.isBlank())
                ? productService.listByCategory(category)
                : productService.listAllActive();
            return ResponseEntity.ok(products);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** GET /api/products/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable int id) {
        try {
            Optional<Product> product = productService.getProduct(id);
            return product.<ResponseEntity<?>>map(ResponseEntity::ok)
                          .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                                         .body(Map.of("error", "Product not found.")));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** POST /api/products
     *  Body: { "sellerId","name","description","price","category","condition","stock","imageUrl","fulfillmentType" }
     */
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody Map<String, String> body) {
        try {
            Product created = productService.addProduct(
                Integer.parseInt(body.get("sellerId")),
                body.get("name"),
                body.get("description"),
                new BigDecimal(body.get("price")),
                body.get("category"),
                Product.Condition.valueOf(body.getOrDefault("condition", "NEW").toUpperCase()),
                Integer.parseInt(body.get("stock")),
                body.get("imageUrl"),
                Product.FulfillmentType.valueOf(body.getOrDefault("fulfillmentType", "BOTH").toUpperCase())
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** PUT /api/products/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable int id,
                                           @RequestBody Map<String, String> body) {
        try {
            Product existing = productService.getProduct(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

            if (body.containsKey("name"))            existing.setName(body.get("name"));
            if (body.containsKey("description"))     existing.setDescription(body.get("description"));
            if (body.containsKey("price"))           existing.setPrice(new BigDecimal(body.get("price")));
            if (body.containsKey("stock"))           existing.setStock(Integer.parseInt(body.get("stock")));
            if (body.containsKey("status"))          existing.setStatus(Product.Status.valueOf(body.get("status").toUpperCase()));
            if (body.containsKey("imageUrl"))        existing.setImageUrl(body.get("imageUrl"));

            Product updated = productService.updateProduct(existing);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** DELETE /api/products/{id}?sellerId=X */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable int id,
                                           @RequestParam int sellerId) {
        try {
            productService.deleteProduct(id, sellerId);
            return ResponseEntity.ok(Map.of("message", "Product deleted successfully."));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
