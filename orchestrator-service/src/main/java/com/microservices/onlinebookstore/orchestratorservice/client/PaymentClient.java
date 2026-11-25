package com.microservices.onlinebookstore.orchestratorservice.client;

import com.microservices.onlinebookstore.orchestratorservice.dto.PaymentRequest;
import com.microservices.onlinebookstore.orchestratorservice.dto.PaymentResponse;
import com.microservices.onlinebookstore.orchestratorservice.exception.PaymentNotFoundException;
import com.microservices.onlinebookstore.orchestratorservice.exception.DuplicatePaymentException;
import com.microservices.onlinebookstore.orchestratorservice.exception.PaymentServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://payment-service").build();
    }

    @CircuitBreaker(name = "paymentService", fallbackMethod = "createPaymentFallback")
    public PaymentResponse createPayment(PaymentRequest paymentRequest, String token) {
        return restClient.post()
                .uri("/api/payments")
                .header("Authorization", "Bearer " + token)
                .body(paymentRequest)
                .retrieve()
                .onStatus(
                        status -> status.value() == 409,
                        (request, response) -> {
                            throw new DuplicatePaymentException(paymentRequest.orderId());
                        }
                )
                .body(PaymentResponse.class);
    }

    @CircuitBreaker(name = "paymentService", fallbackMethod = "getPaymentByOrderIdFallback")
    public PaymentResponse getPaymentByOrderId(Long orderId, String token) {
        return restClient.get()
                .uri("/api/payments/order/{orderId}", orderId)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new PaymentNotFoundException(orderId);
                        }
                )
                .body(PaymentResponse.class);
    }

    @CircuitBreaker(name = "paymentService", fallbackMethod = "reconcilePaymentFallback")
    public PaymentResponse reconcilePayment(Long orderId, String token) {
        return restClient.post()
                .uri("/api/payments/{orderId}/reconcile", orderId)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(PaymentResponse.class);
    }

    private PaymentResponse createPaymentFallback(
            PaymentRequest paymentRequest,
            String token,
            Throwable throwable) {

        log.error("Payment Service unavailable while creating payment for order {}. Cause: {}",
                paymentRequest.orderId(), throwable.toString());

        throw new PaymentServiceUnavailableException(
                "Payment Service is currently unavailable");
    }

    private PaymentResponse getPaymentFallback(
            Long orderId,
            String token,
            Throwable throwable) {

        log.error("Payment Service unavailable while retrieving payment for order {}. Cause: {}",
                orderId, throwable.toString());

        throw new PaymentServiceUnavailableException(
                "Payment Service is currently unavailable");
    }

    private PaymentResponse reconcilePaymentFallback(
            Long orderId,
            String token,
            Throwable throwable) {

        log.error("Payment Service unavailable while reconciling payment for order {}. Cause: {}",
                orderId, throwable.toString());

        throw new PaymentServiceUnavailableException(
                "Payment Service is currently unavailable");
    }

}
