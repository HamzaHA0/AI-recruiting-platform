package com.recruitment.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.recruitment.config.GeminiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SkillExtractor {

    private static final Logger log = LoggerFactory.getLogger(SkillExtractor.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final GeminiProperties geminiProperties;
    private final Client client;
    private final int maxRetries;
    private final long baseDelayMs;
    private final String generationModel;

    public SkillExtractor(GeminiProperties geminiProperties, Client client,
                          @Value("${gemini.retry.max-attempts:3}") int maxRetries,
                          @Value("${gemini.retry.base-delay-ms:1000}") long baseDelayMs,
                          @Value("${gemini.generation-model:gemini-2.5-flash}") String generationModel) {
        this.geminiProperties = geminiProperties;
        this.client = client;
        this.maxRetries = maxRetries;
        this.baseDelayMs = baseDelayMs;
        this.generationModel = generationModel;
    }

    public String extractSkills(String text) {
        if (!geminiProperties.isEnabled()) {
            throw new RuntimeException("Gemini is not enabled — cannot extract skills");
        }

        long start = System.currentTimeMillis();
        Exception lastError = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String prompt = "Extract all professional technical skills, soft skills, job titles, and languages from the text below as a flat list of keywords. Return ONLY a valid JSON array of strings (e.g. [\"Java\", \"React\", \"English\"]) with no other text, markdown formatting, or code blocks.\n\nText:\n" + text;

                GenerateContentResponse response = client.models.generateContent(generationModel, prompt, null);
                String textResponse = response.text().trim();

                if (textResponse.startsWith("```")) {
                    textResponse = textResponse.replaceAll("```json|```", "").trim();
                }

                objectMapper.readTree(textResponse);
                long elapsed = System.currentTimeMillis() - start;
                log.info("[SkillExtractor] success — attempt={}/{} duration={}ms", attempt, maxRetries, elapsed);
                return textResponse;

            } catch (Exception e) {
                lastError = e;
                if (attempt < maxRetries) {
                    long delay = baseDelayMs * (long) Math.pow(2, attempt - 1);
                    log.warn("[SkillExtractor] attempt {} failed — retrying in {}ms: {}", attempt, delay, e.getMessage());
                    try { Thread.sleep(delay); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                }
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        throw new RuntimeException("Skill extraction failed after " + maxRetries + " attempts (" + elapsed + "ms): " + (lastError != null ? lastError.getMessage() : "unknown"));
    }
}
