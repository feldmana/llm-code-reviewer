package com.ai.reviewer.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class OllamaClient {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:11434";

    public String ask(String model, String prompt) {

        try {
            ObjectNode json = mapper.createObjectNode();
            json.put("model", model);
            json.put("prompt", prompt);
            json.put("stream", false);

            String body = mapper.writeValueAsString(json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/generate"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            // ✅ FIX: extract only response field
            JsonNode root = mapper.readTree(response.body());

            if (root.has("error")) {
                throw new RuntimeException(root.get("error").asText());
            }

            return root.get("response").asText();

        } catch (Exception e) {
            throw new RuntimeException("Ollama call failed", e);
        }
    }
}