package com.example.demo.model;

import java.io.Serializable;

public class IdempotencyRecord implements Serializable {
    private String status; // PROCESSING hoặc COMPLETED
    private Object response;

    public IdempotencyRecord() {}

    public IdempotencyRecord(String status, Object response) {
        this.status = status;
        this.response = response;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Object getResponse() { return response; }
    public void setResponse(Object response) { this.response = response; }
}