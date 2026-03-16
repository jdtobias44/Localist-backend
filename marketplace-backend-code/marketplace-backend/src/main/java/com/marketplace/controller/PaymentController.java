package com.marketplace.controller;

import com.marketplace.model.Payment;
import com.marketplace.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for payment processing and refunds.
 *
 * Endpoints:
 *   POST /api/payments              - process a payment
 *   GET  /api/payments/{orderId}    - get payment for an order
 *   POST /api/payments/{orderId}/refund - refund a payment
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** POST /api/payments
     *  Body: { "orderId", "method" (CREDIT_CARD|DEBIT_CARD|PAYPAL|CASH), "amount" }
     */
    @PostMapping
    public ResponseEntity<?> processPayment(@RequestBody Map<String, String> body) {
        try {
            Payment payment = paymentService.processPayment(
                Integer.parseInt(body.get("orderId")),
                Payment.Method.valueOf(body.get("method").toUpperCase()),
                new BigDecimal(body.get("amount"))
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** GET /api/payments/{orderId} */
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getPayment(@PathVariable int orderId) {
        try {
            Optional<Payment> payment = paymentService.getPaymentByOrder(orderId);
            return payment.<ResponseEntity<?>>map(ResponseEntity::ok)
                          .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                                         .body(Map.of("error", "No payment found for this order.")));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** POST /api/payments/{orderId}/refund */
    @PostMapping("/{orderId}/refund")
    public ResponseEntity<?> refund(@PathVariable int orderId) {
        try {
            Payment payment = paymentService.refund(orderId);
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
