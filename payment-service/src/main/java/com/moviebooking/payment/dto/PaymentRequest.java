package com.moviebooking.payment.dto;

import java.math.BigDecimal;

public class PaymentRequest {

    private String lockId;
    private BigDecimal amount;
    private String currency = "INR";

    public String getLockId() { return lockId; }
    public void setLockId(String lockId) { this.lockId = lockId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
