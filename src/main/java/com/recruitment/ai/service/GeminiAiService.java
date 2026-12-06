package com.recruitment.ai.service;

import com.recruitment.ai.dto.CandidateProfile;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class GeminiAiService {

    private final SkillExtractor skillExtractor;
    private final EmbeddingService embeddingService;
    private final ResumeParserService resumeParserService;

    public GeminiAiService(SkillExtractor skillExtractor, EmbeddingService embeddingService,
                           ResumeParserService resumeParserService) {
        this.skillExtractor = skillExtractor;
        this.embeddingService = embeddingService;
        this.resumeParserService = resumeParserService;
    }

    public String extractSkills(String text) {
        return skillExtractor.extractSkills(text);
    }

    public float[] getEmbedding(String text) {
        return embeddingService.getEmbedding(text);
    }

    public CandidateProfile parseResumeFile(Path filePath, String mimeType) {
        return resumeParserService.parseResumeFile(filePath, mimeType);
    }
}
