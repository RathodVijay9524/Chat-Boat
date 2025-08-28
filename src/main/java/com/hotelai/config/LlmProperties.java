package com.hotelai.config;



import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm")
@Data
public class LlmProperties {
    private Gemini gemini = new Gemini();
    private Ollama ollama = new Ollama();
    private Openrouter openrouter = new Openrouter();
    // getters/setters...
    @Data
    public static class Gemini {
        private String baseUrl; // e.g. https://generativelanguage.googleapis.com
        private String model;   // e.g. gemini-1.5-flash
        private String apiKey;
        // getters/setters...
    }
    @Data
    public static class Ollama {
        private String baseUrl; // e.g. http://localhost:11434
        private String model;   // e.g. llama3.1
        // getters/setters...
    }
    @Data
    public static class Openrouter {
        private String baseUrl; // e.g. https://openrouter.ai
        private String model;   // e.g. meta-llama/llama-3.1-8b-instruct
        private String apiKey;
        // getters/setters...
    }
}
