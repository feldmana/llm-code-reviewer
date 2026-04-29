package com.ai.reviewer;

import com.ai.reviewer.git.GitService;
import com.ai.reviewer.repo.RepoReader;
import com.ai.reviewer.llm.OllamaClient;
import com.ai.reviewer.service.ReviewService;
import com.ai.utils.FileUtils;

import java.nio.file.Files;
import java.nio.file.Path;

public class App {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Usage: java App <github-repo-url>");
            return;
        }

        String repoUrl = args[0];

        GitService gitService = new GitService();
        RepoReader repoReader = new RepoReader();
        OllamaClient llm = new OllamaClient();
        ReviewService reviewService = new ReviewService(llm);

        System.out.println("🔄 Cloning repo...");

        String localPath = gitService.cloneRepo(repoUrl);

        System.out.println("📂 Reading files...");

        try {
            repoReader.getJavaFiles(localPath)
                    .forEach(file -> {

                        try {
                            String code = Files.readString(file);

                            System.out.println("\n===== " + file.getFileName() + " =====");

                            String review = reviewService.reviewFile(
                                    file.getFileName().toString(),
                                    code
                            );

                            System.out.println(review);

                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });

        } catch (Exception e) {
            throw new RuntimeException("Failed to process repo", e);
        }
        finally {

            // 👇 THIS is where cleanup happens
            if (localPath != null) {
                System.out.println("🧹 Cleaning temp repo...");

                FileUtils.deleteDirectory(Path.of(localPath));
            }
        }

        System.out.println("\n✅ Done");
    }

}