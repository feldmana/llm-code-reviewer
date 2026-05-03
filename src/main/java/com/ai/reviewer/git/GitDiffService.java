package com.ai.reviewer.git;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class GitDiffService {

    private final String repoPath;

    public GitDiffService(String repoPath) {
        this.repoPath = repoPath;
    }

    public String getDiff(String baseRef, String targetRef) {

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "git",
                    "-C",
                    repoPath,
                    "diff",
                    baseRef,
                    targetRef
            );

            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder diff = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                diff.append(line).append("\n");
            }

            process.waitFor();

            return diff.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}