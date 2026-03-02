package com.llm.langchain.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class LlmSessionRefresher {

    private final LlmSessionCache cache;

    public LlmSessionRefresher(LlmSessionCache cache) {
        this.cache = cache;
    }

    @Scheduled(fixedDelayString = "#{${llm.cache.ttl-seconds:480} * 1000 - ${llm.cache.refresh-early-ms:15000}}")
    public void rotate() {
        cache.refreshBlocking();
    }
}