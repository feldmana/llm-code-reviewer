package com.ai.reviewer.service;

import com.ai.reviewer.llm.OllamaClient;

public class ReviewService {

    private final OllamaClient llm;

    public ReviewService(OllamaClient llm) {
        this.llm = llm;
    }

    // =========================
    // FULL FILE REVIEW
    // =========================
    public String reviewFile(String fileName, String code) {

        String prompt = """
                You are a senior Java backend engineer.

                Analyze the following file.

                FILE: %s

                CODE:
                %s

                OUTPUT:
                1. File Description (what it does)
                2. Bugs / Issues
                3. Design Problems
                4. Performance Issues
                5. Recommendations to improve
                """.formatted(fileName, code);

        return llm.ask("llama3", prompt);
    }

    // =========================
    // DIFF-ONLY REVIEW
    // =========================
    public String reviewRaw(String diff) {

        String prompt = """
                You are a senior software engineer reviewing a git diff.

                Focus only on CHANGES.

                DIFF:
                %s

                OUTPUT:
                1. What changed
                2. Potential bugs introduced
                3. Design impact
                4. Recommendations
                """.formatted(diff);

        return llm.ask("llama3", prompt);
    }

    // =========================
    // SMART DIFF (context-aware)
    // =========================
    public String reviewSmart(String diffWithContext) {

        String prompt = """
                You are a senior Java engineer.

                This is a SMART DIFF (includes context + changes).

                %s

                OUTPUT:
                1. Summary of change
                2. Why it matters
                3. Risks introduced
                4. Improvements / refactoring suggestions
                """.formatted(diffWithContext);

        return llm.ask("llama3", prompt);
    }
}