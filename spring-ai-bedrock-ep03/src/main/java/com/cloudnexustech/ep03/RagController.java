package com.cloudnexustech.ep03;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@RestController
class RagController {

    private static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000);

    private final ChatClient chatClient;
    private final QuestionAnswerAdvisor ragAdvisor;
    private final VectorStore vectorStore;
    private final IngestionService ingestion;

    @Value("${rag.top-k}")
    int topK;

    @Value("${pricing.input-per-million}")
    double inPrice;

    @Value("${pricing.output-per-million}")
    double outPrice;

    RagController(ChatClient chatClient, QuestionAnswerAdvisor ragAdvisor,
                  VectorStore vectorStore, IngestionService ingestion) {
        this.chatClient = chatClient;
        this.ragAdvisor = ragAdvisor;
        this.vectorStore = vectorStore;
        this.ingestion = ingestion;
    }

    /** Lesson 5: load the bank's documents into PgVector. */
    @PostMapping("/ingest")
    IngestionService.IngestResult ingest() throws IOException {
        return ingestion.ingest();
    }

    /** Lesson 5: which chunks match a question? No model call, only the vector search. */
    @GetMapping("/search")
    List<Source> search(@RequestParam String q) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder().query(q).topK(topK).build());
        return docs.stream().map(Source::from).toList();
    }

    /** Lesson 6, before: the model alone, without our documents. */
    @GetMapping("/chat")
    String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    /** Lesson 6, after: the same question, answered from our documents. */
    @GetMapping("/rag")
    RagAnswer rag(@RequestParam String message) {
        ChatResponse response = chatClient.prompt()
                .advisors(ragAdvisor)
                .user(message)
                .call()
                .chatResponse();

        List<Document> used = response.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        List<Source> sources = used == null ? List.of() : used.stream().map(Source::from).toList();

        // Lesson 7: RAG adds the chunks to the prompt, so watch the input tokens
        Usage usage = response.getMetadata().getUsage();
        int in = usage.getPromptTokens();
        int out = usage.getCompletionTokens();
        BigDecimal cost = BigDecimal.valueOf(in * inPrice + out * outPrice)
                .divide(MILLION, 8, RoundingMode.HALF_UP);

        return new RagAnswer(response.getResult().getOutput().getText(),
                sources, in, out, cost.toPlainString());
    }

    record RagAnswer(String answer, List<Source> sources,
                     int inputTokens, int outputTokens, String costUsd) {
    }

    /** One retrieved chunk: which file it came from, how similar it was, and how it starts. */
    record Source(String file, Double score, String preview) {
        static Source from(Document d) {
            String text = d.getText() == null ? "" : d.getText().strip();
            String preview = text.length() > 120 ? text.substring(0, 120) + "…" : text;
            Double score = d.getScore() == null ? null : Math.round(d.getScore() * 1000) / 1000.0;
            return new Source(String.valueOf(d.getMetadata().get("file")), score, preview);
        }
    }
}
