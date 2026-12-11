package com.example.arqpruebaslab.payments;

public class PaymentDeclinedException extends RuntimeException {

    private final int statusCode;

    public PaymentDeclinedException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
