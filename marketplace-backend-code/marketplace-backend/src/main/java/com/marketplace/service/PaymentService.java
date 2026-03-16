package com.marketplace.service;

import com.marketplace.model.Order;
import com.marketplace.model.Payment;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.PaymentRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final OrderRepository   orderRepo;

    public PaymentService(PaymentRepository paymentRepo, OrderRepository orderRepo) {
        this.paymentRepo = paymentRepo;
        this.orderRepo   = orderRepo;
    }

    /**
     * Processes a payment for an order.
     * Validates the order exists and the amount matches before saving.
     */
    public Payment processPayment(int orderId, Payment.Method method,
                                  BigDecimal amount) throws SQLException {
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (order.getTotalPrice().compareTo(amount) != 0) {
            throw new IllegalArgumentException(
                "Payment amount does not match order total. Expected: " + order.getTotalPrice());
        }

        Payment payment = new Payment(orderId, method, amount);

        // Simulate payment gateway success (replace with real gateway call)
        boolean paymentSucceeded = simulateGateway(method, amount);

        if (paymentSucceeded) {
            payment.setStatus(Payment.Status.COMPLETED);
            orderRepo.updateStatus(orderId, Order.Status.CONFIRMED);
        } else {
            payment.setStatus(Payment.Status.FAILED);
        }

        return paymentRepo.save(payment);
    }

    public Optional<Payment> getPaymentByOrder(int orderId) throws SQLException {
        return paymentRepo.findByOrderId(orderId);
    }

    public Payment refund(int orderId) throws SQLException {
        Payment payment = paymentRepo.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException("No payment found for order: " + orderId));

        if (payment.getStatus() != Payment.Status.COMPLETED) {
            throw new IllegalStateException("Only completed payments can be refunded.");
        }

        paymentRepo.updateStatus(payment.getPaymentId(), Payment.Status.REFUNDED);
        orderRepo.updateStatus(orderId, Order.Status.CANCELLED);
        payment.setStatus(Payment.Status.REFUNDED);
        return payment;
    }

    // Stub — replace with Stripe/PayPal SDK call
    private boolean simulateGateway(Payment.Method method, BigDecimal amount) {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }
}
