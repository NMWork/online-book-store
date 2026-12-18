package com.microservices.onlinebookstore.orchestratorservice.client;

import io.micrometer.observation.ObservationRegistry;
import org.slf4j.MDC;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder restClientBuilder(ObservationRegistry observationRegistry) {
        return RestClient.builder()
                .observationRegistry(observationRegistry)
                .requestInterceptor((request, body, execution) -> {

                    String correlationId = MDC.get("correlationId");

                    if (correlationId != null && !correlationId.isBlank()) {
                        request.getHeaders().set("X-Correlation-ID", correlationId);
                    }

                    return execution.execute(request, body);
                });
    }

}
