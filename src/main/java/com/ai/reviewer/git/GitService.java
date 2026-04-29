package com.ai.reviewer.git;

public class GitService {

    public String cloneRepo(String repoUrl) {

        try {
            String localPath = System.getProperty("java.io.tmpdir")
                    + "/repo-" + System.currentTimeMillis();

            ProcessBuilder pb = new ProcessBuilder(
                    "git",
                    "clone",
                    repoUrl,
                    localPath
            );

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException("Git clone failed");
            }

            return localPath;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}