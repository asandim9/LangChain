package com.llm.langchain.service;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmWarmup {

    @Bean
    public ApplicationRunner warmup(LlmSessionCache cache) {
        return args -> cache.refreshBlocking();
    }
}
