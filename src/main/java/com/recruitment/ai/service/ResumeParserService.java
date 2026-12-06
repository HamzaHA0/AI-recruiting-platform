package com.recruitment.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.*;
import com.recruitment.ai.dto.CandidateProfile;
import com.recruitment.config.GeminiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Service
public class ResumeParserService {

    private static final Logger log = LoggerFactory.getLogger(ResumeParserService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final GeminiProperties geminiProperties;
    private final Client client;
    private final int maxRetries;
    private final long baseDelayMs;
    private final String generationModel;

    public ResumeParserService(GeminiProperties geminiProperties, Client client,
                                @Value("${gemini.retry.max-attempts:3}") int maxRetries,
                                @Value("${gemini.retry.base-delay-ms:1000}") long baseDelayMs,
                                @Value("${gemini.generation-model:gemini-2.5-flash}") String generationModel) {
        this.geminiProperties = geminiProperties;
        this.client = client;
        this.maxRetries = maxRetries;
        this.baseDelayMs = baseDelayMs;
        this.generationModel = generationModel;
    }

    public CandidateProfile parseResumeFile(Path filePath, String mimeType) {
        if (!geminiProperties.isEnabled()) {
            throw new RuntimeException("Gemini is not enabled — cannot parse resume");
        }

        long start = System.currentTimeMillis();
        Exception lastError = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            com.google.genai.types.File uploadedFile = null;
            try {
                log.info("[ResumeParser] attempt {}/{} — uploading {}", attempt, maxRetries, filePath);
                uploadedFile = client.files.upload(
                        filePath.toFile(),
                        UploadFileConfig.builder().mimeType(mimeType).build()
                );

                Schema schema = Schema.builder()
                        .type(Type.Known.OBJECT)
                        .properties(Map.of(
                                "skills", Schema.builder()
                                        .type(Type.Known.ARRAY)
                                        .items(Schema.builder().type(Type.Known.STRING).build())
                                        .build(),
                                "experienceSummary", Schema.builder().type(Type.Known.STRING).build(),
                                "extractedText", Schema.builder().type(Type.Known.STRING).build()
                        ))
                        .required(List.of("skills", "experienceSummary", "extractedText"))
                        .build();

                GenerateContentConfig config = GenerateContentConfig.builder()
                        .responseMimeType("application/json")
                        .responseSchema(schema)
                        .temperature(0.1f)
                        .build();

                Content content = Content.fromParts(
                        Part.fromUri(uploadedFile.uri().orElse(""), mimeType),
                        Part.fromText("Analyze this document. Extract the candidate's professional technical skills, soft skills, and languages as a flat list. Provide a brief professional summary of their experience. Finally, extract the clean, full text of their CV for indexing.")
                );

                GenerateContentResponse response = client.models.generateContent(
                        generationModel,
                        content,
                        config
                );

                String textResponse = response.text().trim();
                CandidateProfile profile = objectMapper.readValue(textResponse, CandidateProfile.class);

                long elapsed = System.currentTimeMillis() - start;
                log.info("[ResumeParser] success — attempt={}/{} duration={}ms", attempt, maxRetries, elapsed);
                return profile;

            } catch (Exception e) {
                lastError = e;
                if (attempt < maxRetries) {
                    long delay = baseDelayMs * (long) Math.pow(2, attempt - 1);
                    log.warn("[ResumeParser] attempt {} failed — retrying in {}ms: {}", attempt, delay, e.getMessage());
                    try { Thread.sleep(delay); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                }
            } finally {
                if (uploadedFile != null) {
                    try {
                        String fileName = uploadedFile.name().orElse("");
                        if (!fileName.isEmpty()) {
                            client.files.delete(fileName, null);
                        }
                    } catch (Exception e) {
                        log.warn("[ResumeParser] failed to delete temp file", e);
                    }
                }
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        throw new RuntimeException("Resume parsing failed after " + maxRetries + " attempts (" + elapsed + "ms): " + (lastError != null ? lastError.getMessage() : "unknown"));
    }
}
