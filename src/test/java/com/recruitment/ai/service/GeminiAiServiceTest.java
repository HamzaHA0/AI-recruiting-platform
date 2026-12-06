package com.recruitment.ai.service;

import com.recruitment.ai.dto.CandidateProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeminiAiServiceTest {

    @Mock
    private SkillExtractor skillExtractor;

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private ResumeParserService resumeParserService;

    @InjectMocks
    private GeminiAiService geminiAiService;

    @Test
    void extractSkills_delegatesToSkillExtractor() {
        when(skillExtractor.extractSkills("test text")).thenReturn("[\"Java\"]");
        String result = geminiAiService.extractSkills("test text");
        assertEquals("[\"Java\"]", result);
    }

    @Test
    void getEmbedding_delegatesToEmbeddingService() {
        float[] expected = {0.1f, 0.2f};
        when(embeddingService.getEmbedding("test")).thenReturn(expected);
        float[] result = geminiAiService.getEmbedding("test");
        assertArrayEquals(expected, result);
    }

    @Test
    void parseResumeFile_delegatesToResumeParserService() {
        CandidateProfile profile = new CandidateProfile();
        profile.setSkills(List.of("Java"));
        Path path = Path.of("test.pdf");
        when(resumeParserService.parseResumeFile(path, "application/pdf")).thenReturn(profile);

        CandidateProfile result = geminiAiService.parseResumeFile(path, "application/pdf");
        assertEquals(List.of("Java"), result.getSkills());
    }


}
