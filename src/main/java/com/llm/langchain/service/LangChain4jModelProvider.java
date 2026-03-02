package com.llm.langchain.service;

import dev.langchain4j.model.chat.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangChain4jModelProvider {

    @Bean
    public ChatModel chatLanguageModel(LlmSessionCache cache) {
        return cache.getChatModel();
    }
}
