package com.llm.langchain.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GatewayKeyClient {

    private final WebClient webClient;
    private final String modelKeyEndpoint;

    public GatewayKeyClient(WebClient.Builder builder,
                            @Value("${llm.gateway.model-key-endpoint}") String modelKeyEndpoint) {
        this.webClient = builder.build();
        this.modelKeyEndpoint = modelKeyEndpoint;
    }

    public ModelKeyResponse fetchModelKey(String bearerToken) {
        return webClient.post()
                .uri(modelKeyEndpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .retrieve()
                .bodyToMono(ModelKeyResponse.class)
                .block();
    }

    // Adjust fields to exactly match your gateway response
    public record ModelKeyResponse(String apiKey, Long expiresInSeconds) {}
}
