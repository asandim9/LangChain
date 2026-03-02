package com.llm.langchain.service;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class LlmSessionCache {

    public record Session(
            String bearerToken,
            String modelApiKey,
            Instant expiresAt,
            ChatModel chatModel) {
    }

    private final OrgOAuthTokenService oauthTokenService;
    private final GatewayKeyClient gatewayKeyClient;

    private final String gatewayBaseUrl;
    private final String modelName;
    private final Duration ttl;
    private final Duration refreshSkew;

    private final ReentrantReadWriteLock rw = new ReentrantReadWriteLock(true);
    private volatile Session current;

    public LlmSessionCache(
            OrgOAuthTokenService oauthTokenService,
            GatewayKeyClient gatewayKeyClient,
            @Value("${llm.gateway.base-url}") String gatewayBaseUrl,
            @Value("${llm.model.name}") String modelName,
            @Value("${llm.cache.ttl-seconds:480}") long ttlSeconds,
            @Value("${llm.cache.refresh-skew-seconds:10}") long refreshSkewSeconds) {
        this.oauthTokenService = oauthTokenService;
        this.gatewayKeyClient = gatewayKeyClient;
        this.gatewayBaseUrl = gatewayBaseUrl;
        this.modelName = modelName;
        this.ttl = Duration.ofSeconds(ttlSeconds);
        this.refreshSkew = Duration.ofSeconds(refreshSkewSeconds);
    }

    public ChatModel getChatModel() {
        rw.readLock().lock();
        try {
            if (current != null && !isExpired(current)) {
                return current.chatModel();
            }
        } finally {
            rw.readLock().unlock();
        }

        refreshBlocking();

        rw.readLock().lock();
        try {
            if (current == null)
                throw new IllegalStateException("LLM cache empty after refresh");
            return current.chatModel();
        } finally {
            rw.readLock().unlock();
        }
    }


    public void refreshBlocking() {
        rw.writeLock().lock();
        try {
            if (current != null && !isExpired(current))
                return; // double-check

            String bearer = oauthTokenService.getBearerToken();
            var keyResp = gatewayKeyClient.fetchModelKey(bearer);

            if (keyResp == null || keyResp.apiKey() == null || keyResp.apiKey().isBlank()) {
                throw new IllegalStateException("Gateway returned empty apiKey");
            }

            Duration effectiveTtl = ttl;
            if (keyResp.expiresInSeconds() != null && keyResp.expiresInSeconds() > 0) {
                effectiveTtl = Duration.ofSeconds(Math.min(ttl.getSeconds(), keyResp.expiresInSeconds()));
            }

            Instant expiresAt = Instant.now().plus(effectiveTtl);

            // OpenAI-compatible client pointed at your gateway
            ChatModel model = OpenAiChatModel.builder()
                    .baseUrl(gatewayBaseUrl)
                    .apiKey(keyResp.apiKey())
                    .modelName(modelName)
                    .build();

            current = new Session(bearer, keyResp.apiKey(), expiresAt, model);

        } finally {
            rw.writeLock().unlock();
        }
    }

    private boolean isExpired(Session s) {
        return Instant.now().isAfter(s.expiresAt().minus(refreshSkew));
    }
}