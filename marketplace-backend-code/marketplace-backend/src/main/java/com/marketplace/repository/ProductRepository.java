package com.marketplace.repository;

import com.marketplace.model.Product;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {

    private final Connection conn;

    public ProductRepository(Connection conn) {
        this.conn = conn;
    }

    public Product save(Product p) throws SQLException {
        String sql = "INSERT INTO products (seller_id, name, description, price, category, " +
                     "condition_type, stock, image_url, fulfillment_type, status) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getSellerId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setString(5, p.getCategory());
            ps.setString(6, p.getConditionType().name());
            ps.setInt(7, p.getStock());
            ps.setString(8, p.getImageUrl());
            ps.setString(9, p.getFulfillmentType().name());
            ps.setString(10, p.getStatus().name());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) p.setProductId(keys.getInt(1));
        }
        return p;
    }

    public List<Product> findAllActive() throws SQLException {
        String sql = "SELECT * FROM products WHERE status = 'ACTIVE' ORDER BY created_at DESC";
        return queryList(sql);
    }

    public List<Product> findByCategory(String category) throws SQLException {
        String sql = "SELECT * FROM products WHERE status = 'ACTIVE' AND category = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            return extractList(ps.executeQuery());
        }
    }

    public List<Product> findBySellerId(int sellerId) throws SQLException {
        String sql = "SELECT * FROM products WHERE seller_id = ? ORDER BY created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            return extractList(ps.executeQuery());
        }
    }

    public Optional<Product> findById(int productId) throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE products SET name=?, description=?, price=?, category=?, " +
                     "condition_type=?, stock=?, image_url=?, fulfillment_type=?, status=? WHERE product_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrice());
            ps.setString(4, p.getCategory());
            ps.setString(5, p.getConditionType().name());
            ps.setInt(6, p.getStock());
            ps.setString(7, p.getImageUrl());
            ps.setString(8, p.getFulfillmentType().name());
            ps.setString(9, p.getStatus().name());
            ps.setInt(10, p.getProductId());
            ps.executeUpdate();
        }
    }

    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    private List<Product> queryList(String sql) throws SQLException {
        try (Statement st = conn.createStatement()) {
            return extractList(st.executeQuery(sql));
        }
    }

    private List<Product> extractList(ResultSet rs) throws SQLException {
        List<Product> list = new ArrayList<>();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setSellerId(rs.getInt("seller_id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setCategory(rs.getString("category"));
        p.setConditionType(Product.Condition.valueOf(rs.getString("condition_type")));
        p.setStock(rs.getInt("stock"));
        p.setImageUrl(rs.getString("image_url"));
        p.setFulfillmentType(Product.FulfillmentType.valueOf(rs.getString("fulfillment_type")));
        p.setStatus(Product.Status.valueOf(rs.getString("status")));
        p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return p;
    }
}
