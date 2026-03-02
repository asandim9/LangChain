package com.llm.langchain.config;

import com.llm.langchain.service.LlmSessionCache;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class LangChain4jModelConfig {

    @Bean
    @Primary
    public ChatModel chatModel(LlmSessionCache cache) {
        return cache.getChatModel();
    }
}
