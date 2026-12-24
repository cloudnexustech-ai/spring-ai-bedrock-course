package com.cloudnexustech.ep03;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

/** Lesson 4: see what an embedding looks like, and compare two sentences. */
@RestController
class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /** Text in, vector out: shows the size and the first five numbers. */
    @GetMapping("/embed")
    EmbedResult embed(@RequestParam String text) {
        float[] vector = embeddingModel.embed(text);
        return new EmbedResult(text, vector.length, Arrays.copyOf(vector, 5));
    }

    /** How close in meaning are two sentences? 1.0 = same meaning, near 0 = unrelated. */
    @GetMapping("/similarity")
    SimilarityResult similarity(@RequestParam String a, @RequestParam String b) {
        float[] va = embeddingModel.embed(a);
        float[] vb = embeddingModel.embed(b);
        double score = Math.round(cosine(va, vb) * 1000) / 1000.0;
        return new SimilarityResult(a, b, score);
    }

    /** Cosine similarity: the angle between two vectors. */
    static double cosine(float[] a, float[] b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    record EmbedResult(String text, int dimensions, float[] first5) {
    }

    record SimilarityResult(String a, String b, double similarity) {
    }
}
