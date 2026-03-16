package com.marketplace.controller;

import com.marketplace.model.Order;
import com.marketplace.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for placing and viewing orders.
 *
 * Endpoints:
 *   POST /api/orders                          - place order (checkout)
 *   GET  /api/orders?customerId=X             - customer order history
 *   GET  /api/orders/{orderId}                - single order details
 *   PUT  /api/orders/{orderId}/status         - update order status
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** POST /api/orders
     *  Body: { "customerId", "fulfillmentType" (DELIVERY|PICKUP), "deliveryAddress" }
     */
    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody Map<String, String> body) {
        try {
            Order.FulfillmentType fulfillment =
                Order.FulfillmentType.valueOf(body.getOrDefault("fulfillmentType", "DELIVERY").toUpperCase());

            Order order = orderService.placeOrder(
                Integer.parseInt(body.get("customerId")),
                fulfillment,
                body.get("deliveryAddress")
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** GET /api/orders?customerId=1 */
    @GetMapping
    public ResponseEntity<?> getCustomerOrders(@RequestParam int customerId) {
        try {
            List<Order> orders = orderService.getCustomerOrders(customerId);
            return ResponseEntity.ok(orders);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** GET /api/orders/{orderId} */
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable int orderId) {
        try {
            Optional<Order> order = orderService.getOrderById(orderId);
            return order.<ResponseEntity<?>>map(ResponseEntity::ok)
                        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                                       .body(Map.of("error", "Order not found.")));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** PUT /api/orders/{orderId}/status
     *  Body: { "status": "CONFIRMED" | "SHIPPED" | "DELIVERED" | "CANCELLED" }
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable int orderId,
                                          @RequestBody Map<String, String> body) {
        try {
            Order.Status newStatus = Order.Status.valueOf(body.get("status").toUpperCase());
            orderService.updateOrderStatus(orderId, newStatus);
            return ResponseEntity.ok(Map.of("message", "Order status updated to " + newStatus));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
