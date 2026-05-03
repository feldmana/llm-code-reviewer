package com.ai.reviewer.parser;

import com.ai.reviewer.model.ReviewComment;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

public class ReviewParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<ReviewComment> parse(String json) {

        List<ReviewComment> comments = new ArrayList<>();

        try {
            JsonNode root = mapper.readTree(json);

            JsonNode arr = root.get("comments");

            if (arr == null || !arr.isArray()) {
                throw new RuntimeException("Invalid LLM response: missing 'comments' array");
            }

            for (JsonNode node : arr) {

                ReviewComment c = new ReviewComment();

                c.file = safeText(node, "file");
                c.line = safeInt(node, "line");
                c.severity = safeText(node, "severity");
                c.message = safeText(node, "message");
                c.suggestion = safeText(node, "suggestion");

                comments.add(c);
            }

            return comments;

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse LLM JSON response", e);
        }
    }

    // =========================
    // Helpers (safe parsing)
    // =========================

    private String safeText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null ? value.asText() : "";
    }

    private int safeInt(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null ? value.asInt() : -1;
    }
}