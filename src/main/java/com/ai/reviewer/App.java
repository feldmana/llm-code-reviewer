package com.ai.reviewer;

import com.ai.reviewer.git.GitService;
import com.ai.reviewer.git.SmartDiffService;
import com.ai.reviewer.llm.OllamaClient;
import com.ai.reviewer.model.ReviewComment;
import com.ai.reviewer.parser.ReviewParser;
import com.ai.reviewer.repo.RepoReader;
import com.ai.reviewer.service.ReviewService;
import com.ai.reviewer.integration.bitbucket.BitbucketClient;
import com.ai.reviewer.integration.bitbucket.BitbucketCommentService;

import java.nio.file.Files;
import java.nio.file.Path;

public class App {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("""
                Usage:

                FULL  : java App <repo-url>
                DIFF  : java App <repo-url> diff <baseRef> <targetRef>
                SMART : java App <repo-url> smart <baseRef> <targetRef>
                """);
            return;
        }

        String repoUrl = args[0];
        String mode = args.length > 1 ? args[1] : "full";

        String baseRef = args.length > 2 ? args[2] : "HEAD~1";
        String targetRef = args.length > 3 ? args[3] : "HEAD";

        GitService gitService = new GitService();
        RepoReader repoReader = new RepoReader();
        OllamaClient llm = new OllamaClient();
        ReviewService reviewService = new ReviewService(llm);
        ReviewParser parser = new ReviewParser();

        System.out.println("🔄 Cloning repo...");

        String localPath = gitService.cloneRepo(repoUrl);

        try {

            // =========================
            // FULL MODE
            // =========================
            if ("full".equalsIgnoreCase(mode)) {

                System.out.println("📂 FULL repo review...");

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
            }

            // =========================
            // DIFF MODE (delta only)
            // =========================
            else if ("diff".equalsIgnoreCase(mode)) {

                System.out.println("🔍 DIFF review...");

                SmartDiffService diffService = new SmartDiffService(localPath);

                String diff = diffService.getSmartDiff(baseRef, targetRef)
                        .get("diff");

                String review = reviewService.reviewRaw(diff);

                System.out.println("\n===== DIFF REVIEW =====\n");
                System.out.println(review);
            }

            // =========================
            // SMART DIFF MODE (BEST)
            // =========================
            else if ("smart".equalsIgnoreCase(mode)) {

                System.out.println("🧠 SMART DIFF review...");

                SmartDiffService smartDiff = new SmartDiffService(localPath);

                String diff = smartDiff.getSmartDiff(baseRef, targetRef)
                        .get("diff");

                // 1. LLM structured output (JSON)
                String json = reviewService.reviewSmart(diff);

                // 2. Parse into objects
                var comments = parser.parse(json);

                System.out.println("\n===== SMART REVIEW =====\n");
                System.out.println(json);

                // =========================
                // OPTIONAL BITBUCKET INTEGRATION
                // =========================
                String prId = System.getenv("BITBUCKET_PR_ID");

                if (prId != null) {

                    System.out.println("🚀 Posting comments to Bitbucket PR...");

                    String username = System.getenv("BITBUCKET_USER");
                    String password = System.getenv("BITBUCKET_APP_PASSWORD");
                    String workspace = System.getenv("BITBUCKET_WORKSPACE");
                    String repo = System.getenv("BITBUCKET_REPO");

                    BitbucketClient client = new BitbucketClient(username, password);
                    BitbucketCommentService service =
                            new BitbucketCommentService(client);

                    service.publish(comments, workspace, repo, prId);

                    System.out.println("✅ Comments posted to PR");
                }
            }

            else {
                System.out.println("❌ Unknown mode: " + mode);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);

        } finally {
            System.out.println("\n🧹 Cleaning up repo...");
            try {
                deleteDirectory(Path.of(localPath));
            } catch (Exception e) {
                System.out.println("Cleanup failed: " + e.getMessage());
            }
        }
    }

    // =========================
    // Cleanup helper
    // =========================
    private static void deleteDirectory(Path path) throws Exception {
        if (path == null) return;

        try (var files = java.nio.file.Files.walk(path)) {
            files.sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            java.nio.file.Files.deleteIfExists(p);
                        } catch (Exception ignored) {}
                    });
        }
    }

   /* export BITBUCKET_USER="your_username"
    export BITBUCKET_APP_PASSWORD="your_app_password"
    export BITBUCKET_WORKSPACE="your_workspace"
    export BITBUCKET_REPO="your_repo"
    export BITBUCKET_PR_ID="123"*/
}