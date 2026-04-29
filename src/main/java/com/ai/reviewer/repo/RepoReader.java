package com.ai.reviewer.repo;

import java.nio.file.*;
import java.util.stream.Stream;

public class RepoReader {

    public Stream<Path> getJavaFiles(String repoPath) throws Exception {

        return Files.walk(Paths.get(repoPath))
                .filter(p -> p.toString().endsWith(".java"))
                .filter(p -> !p.toString().contains("target"))
                .filter(p -> !p.toString().contains("/test/"))
                .filter(p -> !p.getFileName().toString().endsWith("Test.java"));
    }
}