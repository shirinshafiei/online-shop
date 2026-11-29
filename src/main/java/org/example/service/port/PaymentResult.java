package org.example.service.port;

import java.math.BigDecimal;

/** The answer of the payment gateway for one charge request. */
public class PaymentResult {

    private final String transactionId;
    private final boolean success;
    private final BigDecimal paidAmount;

    public PaymentResult(String transactionId, boolean success, BigDecimal paidAmount) {
        this.transactionId = transactionId;
        this.success = success;
        this.paidAmount = paidAmount;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
}
