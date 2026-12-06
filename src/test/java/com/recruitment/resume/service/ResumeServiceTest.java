package com.recruitment.resume.service;

import com.recruitment.account.entity.Candidate;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.application.entity.Application;
import com.recruitment.application.repository.ApplicationRepository;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.resume.entity.Resume;
import com.recruitment.resume.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private GeminiAiService geminiService;

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private ApplicationRepository applicationRepository;

    private ResumeService resumeService;
    private Candidate candidate;
    private Resume resume;

    @BeforeEach
    void setUp() {
        resumeService = new ResumeService(
                resumeRepository,
                candidateRepository,
                geminiService,
                vectorStoreService,
                applicationRepository,
                "uploads"
        );

        candidate = new Candidate();
        candidate.setId(10L);
        candidate.setSkills("[\"Java\"]");

        resume = new Resume();
        resume.setId(50L);
        resume.setCandidate(candidate);
        resume.setFilePath("uploads/resume_test.pdf");
    }

    @Test
    void deleteResume_existingResume_success() {
        when(resumeRepository.findByCandidateId(10L)).thenReturn(Optional.of(resume));

        resumeService.deleteResume(candidate);

        verify(resumeRepository).delete(resume);
        verify(vectorStoreService).deleteResumeVector(10L);
        verify(candidateRepository).save(candidate);
        assertEquals("[]", candidate.getSkills());
    }

    @Test
    void deleteResume_noResume_resetsSkills() {
        when(resumeRepository.findByCandidateId(10L)).thenReturn(Optional.empty());

        resumeService.deleteResume(candidate);

        verify(resumeRepository, never()).delete(any());
        verify(vectorStoreService).deleteResumeVector(10L);
        verify(candidateRepository).save(candidate);
        assertEquals("[]", candidate.getSkills());
    }

    @Test
    void refreshApplicationScores_success() {
        Application app = new Application();
        app.setId(100L);
        JobOffer job = new JobOffer();
        job.setId(200L);
        app.setJob(job);

        when(applicationRepository.findByCandidateId(10L)).thenReturn(Collections.singletonList(app));
        when(vectorStoreService.getJobOfferVector(200L)).thenReturn(new float[]{0.1f, 0.2f});

        resumeService.refreshApplicationScores(10L, new float[]{0.1f, 0.2f});

        verify(applicationRepository).save(app);
        assertNotNull(app.getMatchingScore());
        assertTrue(app.getMatchingScore() > 0.0);
    }
}
