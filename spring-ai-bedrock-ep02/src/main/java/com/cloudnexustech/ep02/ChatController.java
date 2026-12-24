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

import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
class ChatController {

    private static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000);
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1_000);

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
        // cost = (input tokens x input price + output tokens x output price) / 1,000,000
        BigDecimal cost = BigDecimal.valueOf(in * inPrice + out * outPrice)
                .divide(MILLION, 8, RoundingMode.HALF_UP);
        BigDecimal per1000 = cost.multiply(THOUSAND)
                .setScale(4, RoundingMode.HALF_UP);
        return new ChatAnswer(response.getResult().getOutput().getText(),
                in, out, cost.toPlainString(), per1000.toPlainString());
    }
}
