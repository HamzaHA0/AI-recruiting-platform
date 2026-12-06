package com.recruitment.ai.service;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import io.qdrant.client.grpc.Points.PointStruct;
import io.qdrant.client.grpc.Points.SearchPoints;
import io.qdrant.client.grpc.Points.ScoredPoint;
import io.qdrant.client.grpc.Points.RetrievedPoint;
import io.qdrant.client.PointIdFactory;
import io.qdrant.client.ValueFactory;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.VectorOutputHelper;
import io.qdrant.client.grpc.Points.VectorsOutput;
import io.qdrant.client.grpc.Points.VectorOutput;
import io.qdrant.client.grpc.Points.DenseVector;
import com.recruitment.ai.dto.VectorMatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class VectorStoreService {

    private static final Logger log = LoggerFactory.getLogger(VectorStoreService.class);

    private final Set<String> initializedCollections = ConcurrentHashMap.newKeySet();

    private final QdrantClient qdrantClient;

    private final String resumeCollection;

    private final String jobCollection;

    private final int searchLimit;

    private final int vectorDim;

    public VectorStoreService(QdrantClient qdrantClient,
                              @Value("${qdrant.resume-collection:resumes}") String resumeCollection,
                              @Value("${qdrant.job-collection:jobs}") String jobCollection,
                              @Value("${qdrant.search-limit:100}") int searchLimit,
                              @Value("${qdrant.vector-dim}") int vectorDim) {
        this.qdrantClient = qdrantClient;
        this.resumeCollection = resumeCollection;
        this.jobCollection = jobCollection;
        this.searchLimit = searchLimit;
        this.vectorDim = vectorDim;
    }

    /**
     * Lazily ensures that a Qdrant collection exists before using it.
     */
    private void ensureCollectionExistsLazy(String collectionName) {
        if (!initializedCollections.contains(collectionName)) {
            synchronized (initializedCollections) {
                if (!initializedCollections.contains(collectionName)) {
                    try {
                        List<String> collections = qdrantClient.listCollectionsAsync(Duration.ofSeconds(5)).get();
                        if (!collections.contains(collectionName)) {
                            log.info("Qdrant collection '{}' does not exist. Creating it with dim={}...", collectionName, vectorDim);
                            qdrantClient.createCollectionAsync(
                                    collectionName,
                                    VectorParams.newBuilder()
                                            .setSize(vectorDim)
                                            .setDistance(Distance.Cosine)
                                            .build()
                            ).get();
                            log.info("Qdrant collection '{}' created successfully.", collectionName);
                            initializedCollections.add(collectionName);
                        } else {
                            log.info("Qdrant collection '{}' already exists. Verifying dimension...", collectionName);
                            io.qdrant.client.grpc.Collections.CollectionInfo info =
                                    qdrantClient.getCollectionInfoAsync(collectionName).get();
                            io.qdrant.client.grpc.Collections.VectorsConfig vectorsConfig =
                                    info.getConfig().getParams().getVectorsConfig();
                            int existingDim = (int) vectorsConfig.getParams().getSize();
                            if (existingDim != vectorDim) {
                                log.warn("Collection '{}' has dim={}, expected dim={}. Recreating...",
                                        collectionName, existingDim, vectorDim);
                                qdrantClient.deleteCollectionAsync(collectionName).get();
                                qdrantClient.createCollectionAsync(
                                        collectionName,
                                        io.qdrant.client.grpc.Collections.VectorParams.newBuilder()
                                                .setSize(vectorDim)
                                                .setDistance(io.qdrant.client.grpc.Collections.Distance.Cosine)
                                                .build()
                                ).get();
                                log.info("Collection '{}' recreated with dim={}", collectionName, vectorDim);
                            } else {
                                log.info("Collection '{}' dimension matches (dim={}).", collectionName, vectorDim);
                            }
                            initializedCollections.add(collectionName);
                        }
                    } catch (Exception e) {
                        log.error("Failed to check or create Qdrant collection '{}'. Will try to proceed.", collectionName, e);
                    }
                }
            }
        }
    }

    private List<Float> toFloatList(float[] array) {
        if (array == null) return Collections.emptyList();
        List<Float> list = new ArrayList<>(array.length);
        for (float f : array) {
            list.add(f);
        }
        return list;
    }

    /**
     * Saves or updates a Candidate's Resume embedding vector.
     */
    public void saveResumeVector(Long candidateId, String skills, float[] embedding) {
        ensureCollectionExistsLazy(resumeCollection);

        try {
            PointStruct point = PointStruct.newBuilder()
                    .setId(PointIdFactory.id(candidateId))
                    .setVectors(VectorsFactory.vectors(embedding))
                    .putAllPayload(Map.of(
                            "candidateId", ValueFactory.value(candidateId),
                            "skills", ValueFactory.value(skills)
                    ))
                    .build();

            qdrantClient.upsertAsync(resumeCollection, List.of(point)).get();
            log.info("Saved resume vector embedding for candidateId: {} in Qdrant", candidateId);
        } catch (Exception e) {
            log.error("Error upserting resume vector to Qdrant for candidateId: {}", candidateId, e);
            throw new RuntimeException("Failed to save resume vector to Qdrant", e);
        }
    }

    /**
     * Saves or updates a Job Offer embedding vector.
     */
    public void saveJobOfferVector(Long jobOfferId, Long companyId, float[] embedding) {
        ensureCollectionExistsLazy(jobCollection);

        try {
            PointStruct point = PointStruct.newBuilder()
                    .setId(PointIdFactory.id(jobOfferId))
                    .setVectors(VectorsFactory.vectors(embedding))
                    .putAllPayload(Map.of(
                            "jobOfferId", ValueFactory.value(jobOfferId),
                            "companyId", ValueFactory.value(companyId)
                    ))
                    .build();

            qdrantClient.upsertAsync(jobCollection, List.of(point)).get();
            log.info("Saved job offer vector embedding for jobOfferId: {} in Qdrant", jobOfferId);
        } catch (Exception e) {
            log.error("Error upserting job offer vector to Qdrant for jobOfferId: {}", jobOfferId, e);
            throw new RuntimeException("Failed to save job offer vector to Qdrant", e);
        }
    }

    /**
     * Deletes a Candidate's Resume vector.
     */
    public void deleteResumeVector(Long candidateId) {
        ensureCollectionExistsLazy(resumeCollection);

        try {
            qdrantClient.deleteAsync(resumeCollection, List.of(PointIdFactory.id(candidateId))).get();
            log.info("Deleted resume vector for candidateId: {} from Qdrant", candidateId);
        } catch (Exception e) {
            log.error("Error deleting resume vector from Qdrant for candidateId: {}", candidateId, e);
            throw new RuntimeException("Failed to delete resume vector from Qdrant", e);
        }
    }

    /**
     * Deletes a Job Offer vector.
     */
    public void deleteJobOfferVector(Long jobOfferId) {
        ensureCollectionExistsLazy(jobCollection);

        try {
            qdrantClient.deleteAsync(jobCollection, List.of(PointIdFactory.id(jobOfferId))).get();
            log.info("Deleted job offer vector for jobOfferId: {} from Qdrant", jobOfferId);
        } catch (Exception e) {
            log.error("Error deleting job offer vector from Qdrant for jobOfferId: {}", jobOfferId, e);
            throw new RuntimeException("Failed to delete job offer vector from Qdrant", e);
        }
    }

    /**
     * Clears all data by deleting the collections.
     */
    public void clearAllData() {
        try {
            log.info("Deleting Qdrant collection '{}'...", resumeCollection);
            qdrantClient.deleteCollectionAsync(resumeCollection).get();
        } catch (Exception e) {
            log.warn("Failed to delete resume collection: {}", e.getMessage());
        }
        try {
            log.info("Deleting Qdrant collection '{}'...", jobCollection);
            qdrantClient.deleteCollectionAsync(jobCollection).get();
        } catch (Exception e) {
            log.warn("Failed to delete job collection: {}", e.getMessage());
        }
        initializedCollections.clear();
        log.info("Cleared all Qdrant vectors and collections.");
    }

    /**
     * Helper to extract vector data from a retrieved point.
     */
    private float[] extractVector(RetrievedPoint point) {
        if (point == null || !point.hasVectors()) {
            return null;
        }
        VectorsOutput vectorsOutput = point.getVectors();
        VectorOutput vo = null;

        if (vectorsOutput.hasVector()) {
            vo = vectorsOutput.getVector();
        } else if (vectorsOutput.hasVectors()) {
            Map<String, VectorOutput> vectorMap = vectorsOutput.getVectors().getVectorsMap();
            if (vectorMap.containsKey("gemini_embeddings")) {
                vo = vectorMap.get("gemini_embeddings");
            } else if (!vectorMap.isEmpty()) {
                vo = vectorMap.values().iterator().next();
            }
        }

        if (vo == null) return null;

        DenseVector dv = VectorOutputHelper.getDenseVector(vo);
        if (dv == null) return null;

        List<Float> list = dv.getDataList();
        if (list == null || list.isEmpty()) return null;

        float[] vector = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            vector[i] = list.get(i);
        }
        return vector;
    }

    /**
     * Fetches a Resume vector from Qdrant.
     */
    public float[] getResumeVector(Long candidateId) {
        ensureCollectionExistsLazy(resumeCollection);
        try {
            List<RetrievedPoint> points = qdrantClient.retrieveAsync(
                    resumeCollection,
                    List.of(PointIdFactory.id(candidateId)),
                    false,
                    true,
                    null
            ).get();
            if (!points.isEmpty()) {
                return extractVector(points.get(0));
            }
        } catch (Exception e) {
            log.error("Error retrieving resume vector from Qdrant for candidateId: {}", candidateId, e);
        }
        return null;
    }

    /**
     * Fetches a Job Offer vector from Qdrant.
     */
    public float[] getJobOfferVector(Long jobOfferId) {
        ensureCollectionExistsLazy(jobCollection);
        try {
            List<RetrievedPoint> points = qdrantClient.retrieveAsync(
                    jobCollection,
                    List.of(PointIdFactory.id(jobOfferId)),
                    false,
                    true,
                    null
            ).get();
            if (!points.isEmpty()) {
                return extractVector(points.get(0));
            }
        } catch (Exception e) {
            log.error("Error retrieving job offer vector from Qdrant for jobOfferId: {}", jobOfferId, e);
        }
        return null;
    }

    /**
     * Matches a Job Offer vector against all Candidate Resume vectors using Qdrant similarity search.
     */
    public List<VectorMatch> matchJobToResumes(Long jobOfferId, float threshold) {
        ensureCollectionExistsLazy(resumeCollection);
        ensureCollectionExistsLazy(jobCollection);

        float[] jobVector = getJobOfferVector(jobOfferId);
        if (jobVector == null) {
            log.warn("Job offer vector not found for ID: {}", jobOfferId);
            return Collections.emptyList();
        }

        try {
            SearchPoints searchRequest = SearchPoints.newBuilder()
                    .setCollectionName(resumeCollection)
                    .addAllVector(toFloatList(jobVector))
                    .setScoreThreshold(threshold)
                    .setLimit(searchLimit)
                    .build();

            List<ScoredPoint> results = qdrantClient.searchAsync(searchRequest).get();

            return results.stream()
                    .map(sp -> {
                        long id = sp.getId().hasNum() ? sp.getId().getNum() : 0L;
                        return new VectorMatch(id, sp.getScore());
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Qdrant search failed for jobOfferId: {}", jobOfferId, e);
            return Collections.emptyList();
        }
    }

    /**
     * Matches a Resume vector against all Job Offer vectors using Qdrant similarity search.
     */
    public List<VectorMatch> matchResumeToJobs(Long candidateId, float threshold) {
        ensureCollectionExistsLazy(resumeCollection);
        ensureCollectionExistsLazy(jobCollection);

        float[] resumeVector = getResumeVector(candidateId);
        if (resumeVector == null) {
            log.warn("Resume vector not found for Candidate ID: {}", candidateId);
            return Collections.emptyList();
        }

        try {
            SearchPoints searchRequest = SearchPoints.newBuilder()
                    .setCollectionName(jobCollection)
                    .addAllVector(toFloatList(resumeVector))
                    .setScoreThreshold(threshold)
                    .setLimit(searchLimit)
                    .build();

            List<ScoredPoint> results = qdrantClient.searchAsync(searchRequest).get();

            return results.stream()
                    .map(sp -> {
                        long id = sp.getId().hasNum() ? sp.getId().getNum() : 0L;
                        return new VectorMatch(id, sp.getScore());
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Qdrant search failed for candidateId: {}", candidateId, e);
            return Collections.emptyList();
        }
    }

}
