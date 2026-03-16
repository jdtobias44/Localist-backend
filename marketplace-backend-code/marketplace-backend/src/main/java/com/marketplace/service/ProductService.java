package com.marketplace.service;

import com.marketplace.model.Product;
import com.marketplace.repository.ProductRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductService {

    private final ProductRepository productRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public Product addProduct(int sellerId, String name, String description,
                              BigDecimal price, String category,
                              Product.Condition condition, int stock,
                              String imageUrl, Product.FulfillmentType fulfillmentType) throws SQLException {
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");

        Product p = new Product(sellerId, name, description, price,
                                category, condition, stock, imageUrl, fulfillmentType);
        return productRepo.save(p);
    }

    public List<Product> listAllActive() throws SQLException {
        return productRepo.findAllActive();
    }

    public List<Product> listByCategory(String category) throws SQLException {
        return productRepo.findByCategory(category);
    }

    public List<Product> listBySeller(int sellerId) throws SQLException {
        return productRepo.findBySellerId(sellerId);
    }

    public Optional<Product> getProduct(int productId) throws SQLException {
        return productRepo.findById(productId);
    }

    public Product updateProduct(Product updated) throws SQLException {
        productRepo.findById(updated.getProductId())
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + updated.getProductId()));
        productRepo.update(updated);
        return updated;
    }

    public void deleteProduct(int productId, int requestingSellerId) throws SQLException {
        Product p = productRepo.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        if (p.getSellerId() != requestingSellerId) {
            throw new SecurityException("You are not authorized to delete this product.");
        }
        productRepo.delete(productId);
    }
}
