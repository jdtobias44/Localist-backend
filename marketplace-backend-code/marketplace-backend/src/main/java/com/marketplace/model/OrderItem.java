package com.marketplace.model;

import java.math.BigDecimal;

public class OrderItem {

    private int orderItemId;
    private int orderId;
    private int productId;
    private int quantity;
    private BigDecimal priceAtPurchase;

    public OrderItem() {}

    public OrderItem(int orderId, int productId, int quantity, BigDecimal priceAtPurchase) {
        this.orderId          = orderId;
        this.productId        = productId;
        this.quantity         = quantity;
        this.priceAtPurchase  = priceAtPurchase;
    }

    public int getOrderItemId()                              { return orderItemId; }
    public void setOrderItemId(int orderItemId)              { this.orderItemId = orderItemId; }
    public int getOrderId()                                  { return orderId; }
    public void setOrderId(int orderId)                      { this.orderId = orderId; }
    public int getProductId()                                { return productId; }
    public void setProductId(int productId)                  { this.productId = productId; }
    public int getQuantity()                                 { return quantity; }
    public void setQuantity(int quantity)                    { this.quantity = quantity; }
    public BigDecimal getPriceAtPurchase()                   { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal p)             { this.priceAtPurchase = p; }
}
