package com.llm.langchain.service;

import com.llm.langchain.service.LlmSessionCache;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final LlmSessionCache sessionCache;

    public ChatService(LlmSessionCache sessionCache) {
        this.sessionCache = sessionCache;
    }

    public String ask(String prompt) {
        ChatModel model = sessionCache.getChatModel();
        return model.chat(prompt);
    }
}
