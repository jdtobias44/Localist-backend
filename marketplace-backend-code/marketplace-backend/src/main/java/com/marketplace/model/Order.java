package com.marketplace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Order {

    public enum Status          { PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }
    public enum FulfillmentType { DELIVERY, PICKUP }

    private int orderId;
    private int customerId;
    private BigDecimal totalPrice;
    private Status status;
    private FulfillmentType fulfillmentType;
    private String deliveryAddress;
    private LocalDateTime createdAt;
    private List<OrderItem> items;  // populated by service layer

    public Order() {}

    public Order(int customerId, BigDecimal totalPrice,
                 FulfillmentType fulfillmentType, String deliveryAddress) {
        this.customerId      = customerId;
        this.totalPrice      = totalPrice;
        this.fulfillmentType = fulfillmentType;
        this.deliveryAddress = deliveryAddress;
        this.status          = Status.PENDING;
    }

    // Getters & Setters
    public int getOrderId()                                { return orderId; }
    public void setOrderId(int orderId)                    { this.orderId = orderId; }
    public int getCustomerId()                             { return customerId; }
    public void setCustomerId(int customerId)              { this.customerId = customerId; }
    public BigDecimal getTotalPrice()                      { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice)       { this.totalPrice = totalPrice; }
    public Status getStatus()                              { return status; }
    public void setStatus(Status status)                   { this.status = status; }
    public FulfillmentType getFulfillmentType()            { return fulfillmentType; }
    public void setFulfillmentType(FulfillmentType f)      { this.fulfillmentType = f; }
    public String getDeliveryAddress()                     { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public LocalDateTime getCreatedAt()                    { return createdAt; }
    public void setCreatedAt(LocalDateTime t)              { this.createdAt = t; }
    public List<OrderItem> getItems()                      { return items; }
    public void setItems(List<OrderItem> items)            { this.items = items; }
}
