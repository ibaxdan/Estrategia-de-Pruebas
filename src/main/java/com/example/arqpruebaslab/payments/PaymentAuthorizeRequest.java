package com.example.arqpruebaslab.payments;

import java.math.BigDecimal;

public record PaymentAuthorizeRequest(String orderId, BigDecimal amount, String currency) {
}
