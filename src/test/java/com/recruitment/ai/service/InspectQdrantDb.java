package com.recruitment.ai.service;

import io.qdrant.client.QdrantClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.util.List;

@SpringBootTest
public class InspectQdrantDb {

    @Autowired
    private QdrantClient client;

    @Test
    public void printQdrantStatus() {
        System.out.println("\n=================================================");
        System.out.println("🔍 TESTING LIVE CONNECTION TO QDRANT CLOUD...");
        System.out.println("=================================================");
        try {
            List<String> collections = client.listCollectionsAsync(Duration.ofSeconds(10)).get();
            System.out.println("✅ CONNECTION SUCCESSFUL!");
            System.out.println("📂 Active collections found: " + collections);
        } catch (Exception e) {
            System.err.println("❌ CONNECTION FAILED!");
            System.err.println("Reason: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=================================================\n");
    }

    @Test
    public void printEmbedContentResponseMethods() {
        System.out.println("\n=================================================");
        System.out.println("🔍 REFLECTING EMBEDCONTENTRESPONSE METHODS...");
        System.out.println("=================================================");
        for (java.lang.reflect.Method m : com.google.genai.types.EmbedContentResponse.class.getDeclaredMethods()) {
            System.out.println("METHOD: " + m.toString());
        }
        System.out.println("\n🔍 REFLECTING FILE METHODS...");
        System.out.println("=================================================");
        for (java.lang.reflect.Method m : com.google.genai.types.File.class.getDeclaredMethods()) {
            System.out.println("FILE METHOD: " + m.toString());
        }
        System.out.println("=================================================\n");
    }
}
