package com.example.arqpruebaslab.payments;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PaymentAuthorizeWireMockTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void shouldReturnAuthorizedWhenGatewayReturns200() {
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(matchingJsonPath("$.orderId", equalTo("ORD-2001")))
                .withRequestBody(matchingJsonPath("$.currency", equalTo("USD")))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "authorizationId": "AUTH-2001",
                                  "status": "AUTHORIZED"
                                }
                                """)));

        PaymentGatewayClient client = new PaymentGatewayClient(wireMock.baseUrl());
        PaymentAuthorizeResponse response = client.authorize(
                new PaymentAuthorizeRequest("ORD-2001", new BigDecimal("250.00"), "USD"));

        assertThat(response).isNotNull();
        assertThat(response.authorizationId()).isEqualTo("AUTH-2001");
        assertThat(response.status()).isEqualTo("AUTHORIZED");

        wireMock.verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }

    @Test
    void shouldThrowPaymentDeclinedExceptionWhenGatewayReturns402() {
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(matchingJsonPath("$.orderId", equalTo("ORD-4020")))
                .willReturn(aResponse()
                        .withStatus(402)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "error": "INSUFFICIENT_FUNDS",
                                  "status": "DECLINED"
                                }
                                """)));

        PaymentGatewayClient client = new PaymentGatewayClient(wireMock.baseUrl());
        PaymentAuthorizeRequest request = new PaymentAuthorizeRequest(
                "ORD-4020", new BigDecimal("9999.99"), "USD");

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(PaymentDeclinedException.class)
                .hasMessageContaining("402")
                .extracting(ex -> ((PaymentDeclinedException) ex).getStatusCode())
                .isEqualTo(402);

        wireMock.verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }
}
