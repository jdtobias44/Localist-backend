package com.marketplace.repository;

import com.marketplace.model.Order;
import com.marketplace.model.OrderItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderRepository {

    private final Connection conn;

    public OrderRepository(Connection conn) {
        this.conn = conn;
    }

    /** Saves the Order and all its items in a single transaction. */
    public Order save(Order order) throws SQLException {
        conn.setAutoCommit(false);
        try {
            String sql = "INSERT INTO orders (customer_id, total_price, status, fulfillment_type, delivery_address) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, order.getCustomerId());
                ps.setBigDecimal(2, order.getTotalPrice());
                ps.setString(3, order.getStatus().name());
                ps.setString(4, order.getFulfillmentType().name());
                ps.setString(5, order.getDeliveryAddress());
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) order.setOrderId(keys.getInt(1));
            }

            if (order.getItems() != null) {
                String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price_at_purchase) VALUES (?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    for (OrderItem item : order.getItems()) {
                        item.setOrderId(order.getOrderId());
                        ps.setInt(1, item.getOrderId());
                        ps.setInt(2, item.getProductId());
                        ps.setInt(3, item.getQuantity());
                        ps.setBigDecimal(4, item.getPriceAtPurchase());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
        return order;
    }

    public List<Order> findByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return extractList(ps.executeQuery());
        }
    }

    public List<Order> findBySellerId(int sellerId) throws SQLException {
        String sql = "SELECT DISTINCT o.* FROM orders o " +
                     "JOIN order_items oi ON o.order_id = oi.order_id " +
                     "JOIN products p ON oi.product_id = p.product_id " +
                     "WHERE p.seller_id = ? ORDER BY o.created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            return extractList(ps.executeQuery());
        }
    }

    public Optional<Order> findById(int orderId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public void updateStatus(int orderId, Order.Status status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private List<Order> extractList(ResultSet rs) throws SQLException {
        List<Order> list = new ArrayList<>();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setTotalPrice(rs.getBigDecimal("total_price"));
        o.setStatus(Order.Status.valueOf(rs.getString("status")));
        o.setFulfillmentType(Order.FulfillmentType.valueOf(rs.getString("fulfillment_type")));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return o;
    }
}
