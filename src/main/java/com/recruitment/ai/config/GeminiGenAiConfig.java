package com.recruitment.ai.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import com.recruitment.config.GeminiProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class GeminiGenAiConfig {

    private Client buildClient(GeminiProperties geminiProperties, String apiVersion) {
        String apiKey = geminiProperties.getApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            String envKey = System.getenv("GOOGLE_API_KEY");
            if (envKey == null || envKey.trim().isEmpty()) {
                envKey = System.getenv("GEMINI_API_KEY");
            }
            if (envKey != null && !envKey.trim().isEmpty()) {
                return Client.builder().httpOptions(HttpOptions.builder().apiVersion(apiVersion).build()).build();
            }
            return Client.builder().apiKey("PLACEHOLDER_KEY_DISABLED").httpOptions(HttpOptions.builder().apiVersion(apiVersion).build()).build();
        }
        return Client.builder().apiKey(apiKey).httpOptions(HttpOptions.builder().apiVersion(apiVersion).build()).build();
    }

    @Bean
    @Primary
    public Client geminiClientV1Beta(GeminiProperties geminiProperties) {
        return buildClient(geminiProperties, "v1beta");
    }

    @Bean
    public Client geminiClientV1(GeminiProperties geminiProperties) {
        return buildClient(geminiProperties, "v1");
    }
}
