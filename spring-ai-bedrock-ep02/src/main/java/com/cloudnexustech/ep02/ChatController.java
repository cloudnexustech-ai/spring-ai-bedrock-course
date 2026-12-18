package com.cloudnexustech.ep02;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
class ChatController {

    private final ChatClient chatClient;

    /** USD per 1 million input tokens, for the model in application.yml. */
    @Value("${pricing.input-per-million}")
    double inPrice;

    /** USD per 1 million output tokens, for the model in application.yml. */
    @Value("${pricing.output-per-million}")
    double outPrice;

    ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /** Episode 1: blocking call, returns only the text. */
    @GetMapping("/chat")
    String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    /** Episode 1: streaming call, sends the answer as server-sent events. */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> stream(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    /** Episode 2: the answer plus token usage and the cost of this request. */
    @GetMapping("/chat/usage")
    ChatAnswer chatWithUsage(@RequestParam String message) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .call()
                .chatResponse();
        Usage usage = response.getMetadata().getUsage();
        int in = usage.getPromptTokens();
        int out = usage.getCompletionTokens();
        double cost = (in * inPrice + out * outPrice) / 1e6;
        return new ChatAnswer(
                response.getResult().getOutput().getText(),
                in, out, cost);
    }
}
