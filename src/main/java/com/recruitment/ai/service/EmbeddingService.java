package com.recruitment.ai.service;

import com.google.genai.Client;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;
import com.recruitment.config.GeminiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private final GeminiProperties geminiProperties;
    private final Client client;
    private final int maxRetries;
    private final long baseDelayMs;
    private final String embeddingModel;
    private final int outputDimensionality;

    public EmbeddingService(GeminiProperties geminiProperties, @Qualifier("geminiClientV1") Client client,
                            @Value("${gemini.retry.max-attempts:3}") int maxRetries,
                            @Value("${gemini.retry.base-delay-ms:1000}") long baseDelayMs,
                            @Value("${gemini.embedding-model}") String embeddingModel,
                            @Value("${qdrant.vector-dim}") int outputDimensionality) {
        this.geminiProperties = geminiProperties;
        this.client = client;
        this.maxRetries = maxRetries;
        this.baseDelayMs = baseDelayMs;
        this.embeddingModel = embeddingModel;
        this.outputDimensionality = outputDimensionality;
    }

    public float[] getEmbedding(String text) {
        if (!geminiProperties.isEnabled()) {
            throw new RuntimeException("Gemini is not enabled — cannot generate embedding");
        }

        long start = System.currentTimeMillis();
        Exception lastError = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                EmbedContentConfig config = EmbedContentConfig.builder()
                        .outputDimensionality(outputDimensionality)
                        .build();
                EmbedContentResponse response = client.models.embedContent(
                        embeddingModel,
                        text,
                        config
                );

                Optional<List<ContentEmbedding>> embeddingsOpt = response.embeddings();
                if (embeddingsOpt.isEmpty() || embeddingsOpt.get().isEmpty()) {
                    throw new RuntimeException("API returned empty embedding");
                }

                List<ContentEmbedding> embeddings = embeddingsOpt.get();
                Optional<List<Float>> listOpt = embeddings.get(0).values();
                if (listOpt.isEmpty() || listOpt.get().isEmpty()) {
                    throw new RuntimeException("API returned empty embedding array");
                }

                List<Float> list = listOpt.get();
                float[] embedding = new float[list.size()];
                for (int i = 0; i < list.size(); i++) {
                    embedding[i] = list.get(i);
                }

                long elapsed = System.currentTimeMillis() - start;
                log.info("[EmbeddingService] success — attempt={}/{} duration={}ms size={}", attempt, maxRetries, elapsed, embedding.length);
                return embedding;

            } catch (Exception e) {
                lastError = e;
                if (attempt < maxRetries) {
                    long delay = baseDelayMs * (long) Math.pow(2, attempt - 1);
                    log.warn("[EmbeddingService] attempt {} failed — retrying in {}ms: {}", attempt, delay, e.getMessage());
                    try { Thread.sleep(delay); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                }
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        throw new RuntimeException("Embedding failed after " + maxRetries + " attempts (" + elapsed + "ms): " + (lastError != null ? lastError.getMessage() : "unknown"));
    }
}
