package com.cloudnexustech.ep01;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Builds the shared ChatClient with a default system prompt.
 * Added in the "system prompt" segment of the episode.
 */
@Configuration
class AiConfig {

    static final String SYSTEM_PROMPT = """
            You are a customer-support assistant for a retail bank.
            Answer only questions about banking products and services.
            Keep answers under 120 words.
            If a question is outside banking, or you are not sure,
            say "I don't know" and suggest contacting the bank.
            """;

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }
}
