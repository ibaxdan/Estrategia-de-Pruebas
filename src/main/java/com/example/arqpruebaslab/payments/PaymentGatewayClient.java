package com.example.arqpruebaslab.payments;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

public class PaymentGatewayClient {

    private final RestClient restClient;

    public PaymentGatewayClient(String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public PaymentAuthorizeResponse authorize(PaymentAuthorizeRequest request) {
        return restClient.post()
                .uri("/payments/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .onStatus(
                        status -> status.value() == HttpStatus.PAYMENT_REQUIRED.value(),
                        (req, res) -> {
                            throw new PaymentDeclinedException(
                                    res.getStatusCode().value(),
                                    "Payment authorization declined (HTTP 402)");
                        })
                .body(PaymentAuthorizeResponse.class);
    }
}
