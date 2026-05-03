package com.ai.reviewer.git;

import java.io.*;
import java.util.*;

public class SmartDiffService {

    private final String repoPath;

    public SmartDiffService(String repoPath) {
        this.repoPath = repoPath;
    }

    public Map<String, String> getSmartDiff(String baseRef, String targetRef) {

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "git",
                    "-C",
                    repoPath,
                    "diff",
                    baseRef,
                    targetRef,
                    "--unified=5"   // 👈 KEY CHANGE
            );

            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder output = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            process.waitFor();

            // For now return single blob (we can split later per file)
            return Map.of("diff", output.toString());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}