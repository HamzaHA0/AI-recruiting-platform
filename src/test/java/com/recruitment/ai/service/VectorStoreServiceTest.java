package com.recruitment.ai.service;

import com.google.common.util.concurrent.Futures;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points.SearchPoints;
import io.qdrant.client.grpc.Points.ScoredPoint;
import io.qdrant.client.grpc.Points.RetrievedPoint;
import io.qdrant.client.grpc.Points.VectorsOutput;
import io.qdrant.client.grpc.Points.VectorOutput;
import com.recruitment.ai.dto.VectorMatch;
import io.qdrant.client.PointIdFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VectorStoreServiceTest {

    @Mock
    private QdrantClient qdrantClient;

    private VectorStoreService vectorStoreService;

    @BeforeEach
    void setUp() {
        vectorStoreService = new VectorStoreService(qdrantClient, "resumes", "jobs", 100, 3072);
    }

    private void mockCollectionExists(String collectionName, int dim) {
        when(qdrantClient.listCollectionsAsync(any(Duration.class)))
                .thenReturn(Futures.immediateFuture(List.of(collectionName)));
        Collections.CollectionInfo info = Collections.CollectionInfo.newBuilder()
                .setConfig(Collections.CollectionConfig.newBuilder()
                        .setParams(Collections.CollectionParams.newBuilder()
                                .setVectorsConfig(Collections.VectorsConfig.newBuilder()
                                        .setParams(Collections.VectorParams.newBuilder()
                                                .setSize(dim)
                                                .build())
                                        .build())
                                .build())
                        .build())
                .build();
        when(qdrantClient.getCollectionInfoAsync(eq(collectionName)))
                .thenReturn(Futures.immediateFuture(info));
    }

    @Test
    void saveResumeVector_success() {
        mockCollectionExists("resumes", 3072);
        when(qdrantClient.upsertAsync(anyString(), anyList())).thenReturn(Futures.immediateFuture(null));

        float[] embedding = {0.1f, 0.2f};
        vectorStoreService.saveResumeVector(1L, "[\"Java\"]", embedding);

        verify(qdrantClient, times(1)).upsertAsync(eq("resumes"), anyList());
    }

    @Test
    void saveJobOfferVector_success() {
        mockCollectionExists("jobs", 3072);
        when(qdrantClient.upsertAsync(anyString(), anyList())).thenReturn(Futures.immediateFuture(null));

        float[] embedding = {0.1f, 0.2f};
        vectorStoreService.saveJobOfferVector(1L, 2L, embedding);

        verify(qdrantClient, times(1)).upsertAsync(eq("jobs"), anyList());
    }

    @Test
    void deleteResumeVector_success() {
        mockCollectionExists("resumes", 3072);
        when(qdrantClient.deleteAsync(anyString(), anyList())).thenReturn(Futures.immediateFuture(null));

        vectorStoreService.deleteResumeVector(1L);

        verify(qdrantClient, times(1)).deleteAsync(eq("resumes"), anyList());
    }

    @Test
    void deleteJobOfferVector_success() {
        mockCollectionExists("jobs", 3072);
        when(qdrantClient.deleteAsync(anyString(), anyList())).thenReturn(Futures.immediateFuture(null));

        vectorStoreService.deleteJobOfferVector(1L);

        verify(qdrantClient, times(1)).deleteAsync(eq("jobs"), anyList());
    }

    @Test
    void getResumeVector_qdrantSuccess() {
        mockCollectionExists("resumes", 3072);

        List<Float> floatVector = List.of(0.5f, 0.5f);
        VectorOutput vectorOutput = VectorOutput.newBuilder()
                .addAllData(floatVector)
                .build();
        VectorsOutput vectorsOutput = VectorsOutput.newBuilder()
                .setVector(vectorOutput)
                .build();
        RetrievedPoint point = RetrievedPoint.newBuilder()
                .setId(PointIdFactory.id(1L))
                .setVectors(vectorsOutput)
                .build();
        when(qdrantClient.retrieveAsync(eq("resumes"), anyList(), anyBoolean(), anyBoolean(), any()))
                .thenReturn(Futures.immediateFuture(List.of(point)));

        float[] result = vectorStoreService.getResumeVector(1L);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(0.5f, result[0]);
    }

    @Test
    void getResumeVector_qdrantFailure_returnsNull() {
        mockCollectionExists("resumes", 3072);
        when(qdrantClient.retrieveAsync(anyString(), anyList(), anyBoolean(), anyBoolean(), any()))
                .thenThrow(new RuntimeException("Qdrant error"));

        float[] result = vectorStoreService.getResumeVector(1L);
        assertNull(result);
    }

    @Test
    void matchJobToResumes_qdrantSuccess() {
        when(qdrantClient.listCollectionsAsync(any(Duration.class))).thenReturn(Futures.immediateFuture(List.of("resumes", "jobs")));
        when(qdrantClient.getCollectionInfoAsync(anyString()))
                .thenAnswer(invocation -> Futures.immediateFuture(Collections.CollectionInfo.newBuilder()
                        .setConfig(Collections.CollectionConfig.newBuilder()
                                .setParams(Collections.CollectionParams.newBuilder()
                                        .setVectorsConfig(Collections.VectorsConfig.newBuilder()
                                                .setParams(Collections.VectorParams.newBuilder()
                                                        .setSize(3072)
                                                        .build())
                                                .build())
                                        .build())
                                .build())
                        .build()));

        List<Float> floatVector = List.of(0.3f, 0.4f);
        VectorOutput vectorOutput = VectorOutput.newBuilder()
                .addAllData(floatVector)
                .build();
        VectorsOutput vectorsOutput = VectorsOutput.newBuilder()
                .setVector(vectorOutput)
                .build();
        RetrievedPoint jobPoint = RetrievedPoint.newBuilder()
                .setId(PointIdFactory.id(100L))
                .setVectors(vectorsOutput)
                .build();
        when(qdrantClient.retrieveAsync(eq("jobs"), anyList(), anyBoolean(), anyBoolean(), any()))
                .thenReturn(Futures.immediateFuture(List.of(jobPoint)));

        ScoredPoint scoredPoint = ScoredPoint.newBuilder()
                .setId(PointIdFactory.id(1L))
                .setScore(0.85f)
                .build();
        when(qdrantClient.searchAsync(any(SearchPoints.class)))
                .thenReturn(Futures.immediateFuture(List.of(scoredPoint)));

        List<VectorMatch> matches = vectorStoreService.matchJobToResumes(100L, 0.6f);
        assertEquals(1, matches.size());
        assertEquals(1L, matches.get(0).getId());
        assertEquals(0.85f, matches.get(0).getScore());
    }

    @Test
    void matchJobToResumes_qdrantFailure_returnsEmpty() {
        when(qdrantClient.listCollectionsAsync(any(Duration.class))).thenReturn(Futures.immediateFuture(List.of("resumes", "jobs")));
        when(qdrantClient.getCollectionInfoAsync(anyString()))
                .thenAnswer(invocation -> Futures.immediateFuture(Collections.CollectionInfo.newBuilder()
                        .setConfig(Collections.CollectionConfig.newBuilder()
                                .setParams(Collections.CollectionParams.newBuilder()
                                        .setVectorsConfig(Collections.VectorsConfig.newBuilder()
                                                .setParams(Collections.VectorParams.newBuilder()
                                                        .setSize(3072)
                                                        .build())
                                                .build())
                                        .build())
                                .build())
                        .build()));

        when(qdrantClient.retrieveAsync(eq("jobs"), anyList(), anyBoolean(), anyBoolean(), any()))
                .thenThrow(new RuntimeException("Qdrant error fetching job vector"));

        List<VectorMatch> matches = vectorStoreService.matchJobToResumes(100L, 0.6f);
        assertTrue(matches.isEmpty());
    }
}
