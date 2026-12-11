package com.example.arqpruebaslab.payments;

import static org.assertj.core.api.Assertions.assertThat;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payments-service", pactVersion = PactSpecVersion.V3)
class PaymentAuthorizeContractTest {

    @Pact(consumer = "checkout-service")
    RequestResponsePact authorizePaymentPact(PactDslWithProvider builder) {
        PactDslJsonBody requestBody = new PactDslJsonBody()
                .stringType("orderId", "ORD-1001")
                .decimalType("amount", new BigDecimal("150.50"))
                .stringType("currency", "USD");

        PactDslJsonBody responseBody = new PactDslJsonBody()
                .stringType("authorizationId", "AUTH-999")
                .stringValue("status", "AUTHORIZED");

        return builder
                .given("payment gateway is available")
                .uponReceiving("a valid payment authorization request")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(requestBody)
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(responseBody)
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "authorizePaymentPact")
    void shouldAuthorizePaymentAccordingToContract(MockServer mockServer) {
        PaymentGatewayClient client = new PaymentGatewayClient(mockServer.getUrl());
        PaymentAuthorizeRequest request = new PaymentAuthorizeRequest(
                "ORD-1001", new BigDecimal("150.50"), "USD");

        PaymentAuthorizeResponse response = client.authorize(request);

        assertThat(response).isNotNull();
        assertThat(response.authorizationId()).isEqualTo("AUTH-999");
        assertThat(response.status()).isEqualTo("AUTHORIZED");
    }
}
