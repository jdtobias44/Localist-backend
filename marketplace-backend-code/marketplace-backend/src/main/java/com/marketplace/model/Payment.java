package com.marketplace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    public enum Method { CREDIT_CARD, DEBIT_CARD, PAYPAL, CASH }
    public enum Status { PENDING, COMPLETED, FAILED, REFUNDED }

    private int paymentId;
    private int orderId;
    private Method method;
    private Status status;
    private BigDecimal amount;
    private LocalDateTime processedAt;

    public Payment() {}

    public Payment(int orderId, Method method, BigDecimal amount) {
        this.orderId = orderId;
        this.method  = method;
        this.amount  = amount;
        this.status  = Status.PENDING;
    }

    public int getPaymentId()                      { return paymentId; }
    public void setPaymentId(int paymentId)        { this.paymentId = paymentId; }
    public int getOrderId()                        { return orderId; }
    public void setOrderId(int orderId)            { this.orderId = orderId; }
    public Method getMethod()                      { return method; }
    public void setMethod(Method method)           { this.method = method; }
    public Status getStatus()                      { return status; }
    public void setStatus(Status status)           { this.status = status; }
    public BigDecimal getAmount()                  { return amount; }
    public void setAmount(BigDecimal amount)       { this.amount = amount; }
    public LocalDateTime getProcessedAt()          { return processedAt; }
    public void setProcessedAt(LocalDateTime t)    { this.processedAt = t; }
}
