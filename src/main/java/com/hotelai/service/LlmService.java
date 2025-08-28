package com.hotelai.service;

import com.hotelai.config.LlmProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class LlmService {

    private final RestTemplate restTemplate;
    private final LlmProperties props;

    @Value("${chat.provider:openrouter}") // default
    private String defaultProvider;

    public LlmService(RestTemplate restTemplate, LlmProperties props) {
        this.restTemplate = restTemplate;
        this.props = props;
    }

    public String ask(String userMessage) {
        return askWithProvider(defaultProvider, userMessage);
    }

    public String askWithProvider(String provider, String userMessage) {
        try {
            switch (provider.toLowerCase()) {
                case "ollama":     return askOllama(userMessage);
                case "openrouter": return askOpenRouter(userMessage);
                case "gemini":     return askGemini(userMessage);
                default:           return "Unsupported LLM provider: " + provider;
            }
        } catch (RestClientException e) {
            return "Error communicating with LLM: " + e.getMessage();
        } catch (Exception e) {
            return "An unexpected error occurred: " + e.getMessage();
        }
    }

    private String askOllama(String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
                "model", props.getOllama().getModel(),
                "prompt", userMessage,
                "stream", false
        );
        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);

        Map<?,?> resp = restTemplate.postForObject(
                props.getOllama().getBaseUrl() + "/api/generate", req, Map.class);

        if (resp == null || !resp.containsKey("response")) return "No response from Ollama";
        return Objects.toString(resp.get("response"), "");
    }

    private String askOpenRouter(String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(props.getOpenrouter().getApiKey());
        headers.set("HTTP-Referer", "http://localhost:8080"); // optional
        headers.set("X-Title", "SpringBot");

        Map<String, Object> body = Map.of(
                "model", props.getOpenrouter().getModel(),
                "messages", List.of(Map.of("role", "user", "content", userMessage))
        );

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);

        String url = props.getOpenrouter().getBaseUrl() + "/api/v1/chat/completions";
        Map<?,?> resp = restTemplate.postForObject(url, req, Map.class);

        if (resp == null || !resp.containsKey("choices")) return "No response from OpenRouter";
        List<?> choices = (List<?>) resp.get("choices");
        if (choices.isEmpty()) return "No response from OpenRouter";
        Object first = choices.get(0);
        if (!(first instanceof Map)) return "Bad response from OpenRouter";
        Map<?,?> message = (Map<?,?>) ((Map<?,?>) first).get("message");
        if (message == null) return "Bad response from OpenRouter";
        return Objects.toString(message.get("content"), "");
    }

    private String askGemini(String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Either header OR query param is fine. Using query param here:
        String url = props.getGemini().getBaseUrl()
                + "/v1beta/models/" + props.getGemini().getModel()
                + ":generateContent?key=" + props.getGemini().getApiKey();

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", userMessage)))
                )
        );

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
        Map<?,?> resp = restTemplate.postForObject(url, req, Map.class);

        if (resp == null || !resp.containsKey("candidates")) return "No response from Gemini";
        List<?> cands = (List<?>) resp.get("candidates");
        if (cands.isEmpty()) return "No response from Gemini";
        Map<?,?> content = (Map<?,?>) ((Map<?,?>) cands.get(0)).get("content");
        if (content == null) return "Bad response from Gemini";
        List<?> parts = (List<?>) content.get("parts");
        if (parts == null || parts.isEmpty()) return "Bad response from Gemini";
        Object text = ((Map<?,?>) parts.get(0)).get("text");
        return Objects.toString(text, "");
    }
}
