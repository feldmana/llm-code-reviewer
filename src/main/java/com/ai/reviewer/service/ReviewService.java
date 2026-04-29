package com.ai.reviewer.service;

import com.ai.reviewer.llm.OllamaClient;

public class ReviewService {

    private final OllamaClient llm;

    public ReviewService(OllamaClient llm) {
        this.llm = llm;
    }

    public String reviewFile(String fileName, String code) {

        String prompt = """
            You are a senior Java backend engineer performing code review.

            Analyze the following file and return structured feedback.

            FILE NAME:
            %s

            CODE:
            %s

            OUTPUT FORMAT (IMPORTANT):

            1. FILE DESCRIPTION
            - What this file does
            - Its responsibility in the system

            2. CODE REVIEW
            - Bugs
            - Design issues
            - Code smells
            - Performance issues

            3. RECOMMENDATIONS
            - How to improve it
            - Refactoring suggestions
            - Best practices improvements

            Keep it clear and structured.
            """.formatted(fileName, code);

        return llm.ask("llama3", prompt);
    }
}