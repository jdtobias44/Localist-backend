package com.marketplace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {

    public enum Condition      { NEW, USED, LIKE_NEW, FAIR }
    public enum FulfillmentType { DELIVERY, PICKUP, BOTH }
    public enum Status          { ACTIVE, INACTIVE, SOLD_OUT }

    private int productId;
    private int sellerId;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Condition conditionType;
    private int stock;
    private String imageUrl;
    private FulfillmentType fulfillmentType;
    private Status status;
    private LocalDateTime createdAt;

    public Product() {}

    public Product(int sellerId, String name, String description, BigDecimal price,
                   String category, Condition conditionType, int stock,
                   String imageUrl, FulfillmentType fulfillmentType) {
        this.sellerId        = sellerId;
        this.name            = name;
        this.description     = description;
        this.price           = price;
        this.category        = category;
        this.conditionType   = conditionType;
        this.stock           = stock;
        this.imageUrl        = imageUrl;
        this.fulfillmentType = fulfillmentType;
        this.status          = Status.ACTIVE;
    }

    // Getters & Setters
    public int getProductId()                              { return productId; }
    public void setProductId(int productId)                { this.productId = productId; }
    public int getSellerId()                               { return sellerId; }
    public void setSellerId(int sellerId)                  { this.sellerId = sellerId; }
    public String getName()                                { return name; }
    public void setName(String name)                       { this.name = name; }
    public String getDescription()                         { return description; }
    public void setDescription(String description)         { this.description = description; }
    public BigDecimal getPrice()                           { return price; }
    public void setPrice(BigDecimal price)                 { this.price = price; }
    public String getCategory()                            { return category; }
    public void setCategory(String category)               { this.category = category; }
    public Condition getConditionType()                    { return conditionType; }
    public void setConditionType(Condition conditionType)  { this.conditionType = conditionType; }
    public int getStock()                                  { return stock; }
    public void setStock(int stock)                        { this.stock = stock; }
    public String getImageUrl()                            { return imageUrl; }
    public void setImageUrl(String imageUrl)               { this.imageUrl = imageUrl; }
    public FulfillmentType getFulfillmentType()            { return fulfillmentType; }
    public void setFulfillmentType(FulfillmentType f)      { this.fulfillmentType = f; }
    public Status getStatus()                              { return status; }
    public void setStatus(Status status)                   { this.status = status; }
    public LocalDateTime getCreatedAt()                    { return createdAt; }
    public void setCreatedAt(LocalDateTime t)              { this.createdAt = t; }
}
