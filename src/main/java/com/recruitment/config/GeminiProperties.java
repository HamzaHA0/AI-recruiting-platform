package com.recruitment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "gemini")
public class GeminiProperties {

    /**
     * API Key for the Gemini Integration.
     */
    private String apiKey;

    /**
     * Whether Gemini integration is enabled. Falls back to API key presence.
     */
    private Boolean enabled;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public boolean isEnabled() {
        if (enabled != null) return enabled;
        String key = getApiKey();
        return key != null && !key.trim().isEmpty();
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
