package com.cloudnexustech.ep03;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The shared ChatClient, and the RAG advisor that adds our bank's documents to a prompt.
 */
@Configuration
class AiConfig {

    static final String SYSTEM_PROMPT = """
            You are a customer-support assistant for CNX Bank, a retail bank.
            Answer only questions about CNX Bank products and services.
            When context from CNX Bank documents is provided, answer only from that context.
            If the answer is not in the context, say "I don't know" and suggest contacting the bank.
            Keep answers under 120 words.
            """;

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }

    /**
     * Before each call: embed the question, find the most similar chunks in PgVector,
     * and add them to the prompt as context.
     */
    @Bean
    QuestionAnswerAdvisor ragAdvisor(VectorStore vectorStore,
                                     @Value("${rag.top-k}") int topK,
                                     @Value("${rag.similarity-threshold}") double threshold) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .topK(topK)
                        .similarityThreshold(threshold)
                        .build())
                .build();
    }
}
