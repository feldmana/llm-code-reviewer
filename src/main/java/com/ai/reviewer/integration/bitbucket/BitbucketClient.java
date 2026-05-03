package com.ai.reviewer.integration.bitbucket;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class BitbucketClient {

    private final String username;
    private final String appPassword;

    public BitbucketClient(String username, String appPassword) {
        this.username = username;
        this.appPassword = appPassword;
    }

    public void postComment(String workspace,
                            String repoSlug,
                            String prId,
                            String message) {

        try {
            String endpoint = String.format(
                    "https://api.bitbucket.org/2.0/repositories/%s/%s/pullrequests/%s/comments",
                    workspace, repoSlug, prId
            );

            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);

            // Basic Auth (Bitbucket App Password)
            String auth = username + ":" + appPassword;
            String encoded = Base64.getEncoder()
                    .encodeToString(auth.getBytes(StandardCharsets.UTF_8));

            conn.setRequestProperty("Authorization", "Basic " + encoded);
            conn.setRequestProperty("Content-Type", "application/json");

            String body = """
            {
              "content": {
                "raw": "%s"
              }
            }
            """.formatted(message.replace("\"", "\\\""));

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();

            if (code >= 300) {
                throw new RuntimeException("Failed to post comment. HTTP " + code);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}