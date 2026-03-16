package com.marketplace.service;

import com.marketplace.model.*;
import com.marketplace.repository.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderService {

    private final OrderRepository   orderRepo;
    private final CartRepository    cartRepo;
    private final ProductRepository productRepo;

    public OrderService(OrderRepository orderRepo, CartRepository cartRepo, ProductRepository productRepo) {
        this.orderRepo   = orderRepo;
        this.cartRepo    = cartRepo;
        this.productRepo = productRepo;
    }

    /**
     * Places an order from the customer's current cart.
     * Validates stock, calculates total, creates order items, and clears the cart.
     */
    public Order placeOrder(int customerId, Order.FulfillmentType fulfillmentType,
                            String deliveryAddress) throws SQLException {
        Cart cart = cartRepo.findByCustomerId(customerId)
            .orElseThrow(() -> new IllegalStateException("Cart is empty."));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot place an order with an empty cart.");
        }

        if (fulfillmentType == Order.FulfillmentType.DELIVERY && 
            (deliveryAddress == null || deliveryAddress.isBlank())) {
            throw new IllegalArgumentException("Delivery address is required for delivery orders.");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepo.findById(cartItem.getProductId())
                .orElseThrow(() -> new IllegalStateException("Product no longer available."));

            if (product.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for: " + product.getName());
            }

            OrderItem oi = new OrderItem(0, product.getProductId(),
                                         cartItem.getQuantity(), product.getPrice());
            orderItems.add(oi);

            BigDecimal lineTotal = product.getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(lineTotal);

            // Decrement stock
            product.setStock(product.getStock() - cartItem.getQuantity());
            if (product.getStock() == 0) product.setStatus(Product.Status.SOLD_OUT);
            productRepo.update(product);
        }

        Order order = new Order(customerId, total, fulfillmentType, deliveryAddress);
        order.setItems(orderItems);
        Order saved = orderRepo.save(order);

        // Clear cart after successful order
        cartRepo.clearCart(cart.getCartId());

        return saved;
    }

    public List<Order> getCustomerOrders(int customerId) throws SQLException {
        return orderRepo.findByCustomerId(customerId);
    }

    public List<Order> getSellerOrders(int sellerId) throws SQLException {
        return orderRepo.findBySellerId(sellerId);
    }

    public Optional<Order> getOrderById(int orderId) throws SQLException {
        return orderRepo.findById(orderId);
    }

    public void updateOrderStatus(int orderId, Order.Status newStatus) throws SQLException {
        orderRepo.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        orderRepo.updateStatus(orderId, newStatus);
    }
}
