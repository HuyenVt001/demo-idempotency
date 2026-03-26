package com.example.demo.dto;

import java.io.Serializable;

public class PaymentResponse implements Serializable {
    private String transactionId;
    private String message;

    public PaymentResponse() {}

    public PaymentResponse(String transactionId, String message) {
        this.transactionId = transactionId;
        this.message = message;
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}