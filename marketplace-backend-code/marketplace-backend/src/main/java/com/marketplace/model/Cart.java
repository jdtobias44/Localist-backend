package com.marketplace.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private int cartId;
    private int customerId;
    private LocalDateTime createdAt;
    private List<CartItem> items = new ArrayList<>();

    public Cart() {}
    public Cart(int customerId) { this.customerId = customerId; }

    public int getCartId()                       { return cartId; }
    public void setCartId(int cartId)            { this.cartId = cartId; }
    public int getCustomerId()                   { return customerId; }
    public void setCustomerId(int c)             { this.customerId = c; }
    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime t)    { this.createdAt = t; }
    public List<CartItem> getItems()             { return items; }
    public void setItems(List<CartItem> items)   { this.items = items; }
}
