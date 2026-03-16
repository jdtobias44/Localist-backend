package com.marketplace.repository;

import com.marketplace.model.Payment;
import java.sql.*;
import java.util.Optional;

public class PaymentRepository {

    private final Connection conn;

    public PaymentRepository(Connection conn) {
        this.conn = conn;
    }

    public Payment save(Payment p) throws SQLException {
        String sql = "INSERT INTO payments (order_id, method, status, amount) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getOrderId());
            ps.setString(2, p.getMethod().name());
            ps.setString(3, p.getStatus().name());
            ps.setBigDecimal(4, p.getAmount());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) p.setPaymentId(keys.getInt(1));
        }
        return p;
    }

    public Optional<Payment> findByOrderId(int orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public void updateStatus(int paymentId, Payment.Status status) throws SQLException {
        String sql = "UPDATE payments SET status = ? WHERE payment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, paymentId);
            ps.executeUpdate();
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setOrderId(rs.getInt("order_id"));
        p.setMethod(Payment.Method.valueOf(rs.getString("method")));
        p.setStatus(Payment.Status.valueOf(rs.getString("status")));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setProcessedAt(rs.getTimestamp("processed_at").toLocalDateTime());
        return p;
    }
}
